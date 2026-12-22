package com.cbe.cbebirrtransfer.kotlin.nativebridge

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.cbe.cbebirrtransfer.kotlin.data.BankConfigs
import java.util.regex.Pattern

/**
 * Pure Kotlin AccessibilityService for reading USSD confirmation dialogs
 * (*847#, *127#, *733#), extracting Ethiopian receiver names in English/Amharic,
 * optionally paging multi-page bank menus, and reporting results via listener callback.
 */
class UssdAccessibilityService : AccessibilityService() {

    interface Listener {
        fun onUssdStateChanged(message: String, status: String)
        fun onUssdNameResolved(resolvedName: String, rawText: String)
        fun onUssdError(errorMessage: String)
        fun onUssdCancelled()
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var overlayStatusText: TextView? = null
    private var lastHandledText: String = ""
    private var lastHandledAtMs: Long = 0L
    private var autoReplySteps: Int = 0
    private var tapCount: Int = 0
    private var lastTapAtMs: Long = 0L

    private val timeoutRunnable = Runnable {
        if (isExpectingUssdResponse) {
            isExpectingUssdResponse = false
            hideOverlay()
            CallBridgeHelper.releaseUssdWakeLock()
            listener?.onUssdError("USSD response timed out. Please try again.")
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        windowManager = getSystemService(WINDOW_SERVICE) as? WindowManager
        try {
            val info = serviceInfo ?: AccessibilityServiceInfo()
            info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            info.flags = info.flags or
                AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            info.notificationTimeout = 120L
            serviceInfo = info
        } catch (_: Throwable) {
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !isExpectingUssdResponse) return
        val pkg = event.packageName?.toString().orEmpty().lowercase()
        val isPhonePkg = pkg.contains("phone") ||
            pkg.contains("telecom") ||
            pkg.contains("telephony") ||
            pkg.contains("dialer") ||
            pkg.contains("android.server") ||
            pkg.contains("incallui") ||
            pkg.contains("systemui")
        if (!isPhonePkg) return

        val root = rootInActiveWindow ?: return
        val collected = StringBuilder()
        collectNodeText(root, collected)
        val fullText = collected.toString().replace(Regex("\\s+"), " ").trim()
        if (fullText.length < 4) return

        val now = System.currentTimeMillis()
        if (fullText == lastHandledText && (now - lastHandledAtMs) < 900L) return
        lastHandledText = fullText
        lastHandledAtMs = now

        handleUssdDialog(root, fullText)
    }

    override fun onInterrupt() {
        hideOverlay()
    }

    override fun onDestroy() {
        super.onDestroy()
        hideOverlay()
        mainHandler.removeCallbacks(timeoutRunnable)
        CallBridgeHelper.releaseUssdWakeLock()
        if (instance === this) instance = null
    }

    fun startLookupSession(
        dialCode: String,
        targetBankId: String = "",
        showMaskOverlay: Boolean = true,
        timeoutMs: Long = 35_000L,
    ) {
        pendingLocalDialCode = dialCode
        pendingBankId = targetBankId
        lastHandledText = ""
        lastHandledAtMs = 0L
        autoReplySteps = 0
        isExpectingUssdResponse = true
        CallBridgeHelper.acquireUssdWakeLock(this, timeoutMs + 5_000L)
        mainHandler.removeCallbacks(timeoutRunnable)
        mainHandler.postDelayed(timeoutRunnable, timeoutMs)
        if (showMaskOverlay) {
            showOverlay("Checking recipient name...")
        }
        listener?.onUssdStateChanged("Dialing USSD...", "dialing")
    }

    fun cancelActiveSession() {
        isExpectingUssdResponse = false
        pendingLocalDialCode = ""
        pendingBankId = ""
        mainHandler.removeCallbacks(timeoutRunnable)
        hideOverlay()
        CallBridgeHelper.releaseUssdWakeLock()
        try {
            rootInActiveWindow?.let { root -> clickCancelButton(root) }
        } catch (_: Throwable) {
        }
        listener?.onUssdCancelled()
    }

    private fun handleUssdDialog(root: AccessibilityNodeInfo, text: String) {
        val lower = text.lowercase()

        // 1. Check if this is a "Next" / "More" pagination prompt for other banks
        val bankCfg = pendingBankId.takeIf { it.isNotBlank() }?.let { BankConfigs.BANK_MAP[it] }
        if (bankCfg != null && autoReplySteps < 6) {
            val isMenuList = lower.contains("select bank") ||
                lower.contains("choose bank") ||
                lower.contains("ባንክ ይምረጡ") ||
                lower.contains("next") && lower.contains("99") ||
                lower.contains("ቀጣይ")
            if (isMenuList) {
                val hintTokens = bankCfg.cbe847NameHints.split("|")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() }
                val matchedNum = findMenuNumberForHints(text, hintTokens)
                if (matchedNum != null) {
                    if (submitUssdInput(root, matchedNum)) {
                        autoReplySteps++
                        updateOverlay("Selecting ${bankCfg.name}...")
                        return
                    }
                } else if (lower.contains("99.") || lower.contains("99 ") || lower.contains("8.more") || lower.contains("8.")) {
                    val nextToken = if (lower.contains("99")) "99" else "8"
                    if (submitUssdInput(root, nextToken)) {
                        autoReplySteps++
                        updateOverlay("Searching bank list...")
                        return
                    }
                }
            }
        }

        // 2. Try extracting the recipient full name
        val extracted = extractReceiverName(text)
        if (extracted.isNotBlank()) {
            finishWithSuccess(extracted, text, root)
            return
        }

        // 3. Check for explicit error / invalid account / PIN errors
        if (isExplicitUssdError(lower)) {
            isExpectingUssdResponse = false
            mainHandler.removeCallbacks(timeoutRunnable)
            hideOverlay()
            CallBridgeHelper.releaseUssdWakeLock()
            clickCancelButton(root)
            listener?.onUssdError(cleanUssdError(text))
        }
    }

    private fun finishWithSuccess(name: String, rawText: String, root: AccessibilityNodeInfo) {
        isExpectingUssdResponse = false
        pendingLocalDialCode = ""
        pendingBankId = ""
        mainHandler.removeCallbacks(timeoutRunnable)
        hideOverlay()
        CallBridgeHelper.releaseUssdWakeLock()
        clickCancelButton(root)
        listener?.onUssdNameResolved(name, rawText)
    }

    private fun collectNodeText(node: AccessibilityNodeInfo?, out: StringBuilder) {
        if (node == null) return
        val txt = node.text?.toString()?.trim().orEmpty()
        if (txt.isNotEmpty()) {
            val isButtonLabel = txt.equals("OK", ignoreCase = true) ||
                txt.equals("Cancel", ignoreCase = true) ||
                txt.equals("Send", ignoreCase = true) ||
                txt.equals("Dismiss", ignoreCase = true)
            if (!isButtonLabel) {
                out.append(txt).append(' ')
            }
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectNodeText(child, out)
        }
    }

    private fun findMenuNumberForHints(text: String, hints: List<String>): String? {
        val pattern = Pattern.compile("(\\d{1,2})\\s*[.):-]\\s*([^\\n]+)")
        val lines = text.replace(Regex("(?<=\\S)\\s+(?=\\d{1,2}\\s*[.):-])"), "\n")
        val matcher = pattern.matcher(lines)
        while (matcher.find()) {
            val num = matcher.group(1) ?: continue
            val label = matcher.group(2)?.lowercase().orEmpty()
            if (hints.any { label.contains(it) }) {
                return num
            }
        }
        return null
    }

    private fun submitUssdInput(root: AccessibilityNodeInfo, value: String): Boolean {
        val inputNode = findEditableNode(root) ?: return false
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value)
        }
        val setOk = inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        if (!setOk) return false
        return clickButtonByKeywords(root, listOf("send", "ok", "reply", "ላክ"))
    }

    private fun findEditableNode(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isEditable || node.className?.toString()?.contains("EditText", ignoreCase = true) == true) {
            return node
        }
        for (i in 0 until node.childCount) {
            val found = findEditableNode(node.getChild(i))
            if (found != null) return found
        }
        return null
    }

    private fun clickCancelButton(root: AccessibilityNodeInfo): Boolean =
        clickButtonByKeywords(root, listOf("cancel", "dismiss", "close", "ሰርዝ", "ዝጋ", "ok"))

    private fun clickButtonByKeywords(node: AccessibilityNodeInfo?, keywords: List<String>): Boolean {
        if (node == null) return false
        val cls = node.className?.toString().orEmpty()
        val label = (node.text ?: node.contentDescription)?.toString()?.trim()?.lowercase().orEmpty()
        if ((cls.contains("Button", ignoreCase = true) || node.isClickable) && label.isNotEmpty()) {
            if (keywords.any { label == it || label.startsWith(it) }) {
                return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
        }
        for (i in 0 until node.childCount) {
            if (clickButtonByKeywords(node.getChild(i), keywords)) return true
        }
        return false
    }

    private fun isExplicitUssdError(lower: String): Boolean {
        val tokens = listOf(
            "invalid", "connection problem", "mmi code", "not found", "does not exist",
            "insufficient", "unregistered", "service unavailable", "try again later",
            "incorrect", "failed", "expired", "አልተገኘም", "ስህተት", "አልተሳካም", "ተቋርጧል",
        )
        return tokens.any { lower.contains(it) }
    }

    private fun cleanUssdError(raw: String): String =
        raw.replace(Regex("\\s+"), " ").trim().take(180)

    private fun extractReceiverName(rawText: String): String {
        val cleaned = rawText.replace(Regex("\\s+"), " ").trim()
        val patterns = listOf(
            Pattern.compile("(?:Name|Account Name|Receiver Name|Recipient|Customer Name|To)\\s*[:\\-]\\s*([A-Za-z][A-Za-z .'-]{2,50})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?:ስም|ተቀባይ)\\s*[:\\-]\\s*([\\p{L}][\\p{L} .'-]{2,50})"),
            Pattern.compile("transfer\\s+ETB\\s+[0-9.,]+\\s+to\\s+([A-Za-z][A-Za-z .'-]{2,50}?)(?:\\s*\\(|\\s+Acct|\\s+on|\\s+enter|,|\\.|\\?|$)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("send\\s+ETB\\s+[0-9.,]+\\s+to\\s+([A-Za-z][A-Za-z .'-]{2,50}?)(?:\\s*\\(|\\s+Acct|\\s+enter|,|\\.|\\?|$)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("to\\s+([A-Z][A-Za-z]+(?:\\s+[A-Z][A-Za-z]+){1,3})\\s*(?:\\(|\\d{6,}|enter pin|please)", Pattern.CASE_INSENSITIVE),
        )
        for (p in patterns) {
            val m = p.matcher(cleaned)
            if (m.find()) {
                val candidate = m.group(1)
                    ?.replace(Regex("\\s+"), " ")
                    ?.trim()
                    ?.trim(',', '.', '-', ':')
                    .orEmpty()
                if (isLikelyPersonName(candidate)) return candidate
            }
        }
        return ""
    }

    private fun isLikelyPersonName(value: String): Boolean {
        if (value.length < 3 || value.length > 52) return false
        val lower = value.lowercase()
        val banned = listOf("amount", "birr", "etb", "account", "bank", "pin", "reason", "service", "charge", "balance", "error", "invalid", "cancel", "enter", "please", "transfer")
        if (banned.any { lower == it || lower.startsWith("$it ") }) return false
        return value.any { it.isLetter() }
    }

    private fun showOverlay(status: String) {
        mainHandler.post {
            try {
                if (overlayView != null) {
                    overlayStatusText?.text = status
                    return@post
                }
                val wm = windowManager ?: (getSystemService(WINDOW_SERVICE) as? WindowManager) ?: return@post
                windowManager = wm

                val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                }

                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT,
                ).apply {
                    gravity = Gravity.CENTER
                }

                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    val padH = dp(20)
                    val padV = dp(18)
                    setPadding(padH, padV, padH, padV)
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#FF7A1C7D"))
                        cornerRadius = dp(16).toFloat()
                    }
                    elevation = dp(12).toFloat()
                }

                val progress = ProgressBar(this).apply {
                    isIndeterminate = true
                }
                val text = TextView(this).apply {
                    this.text = status
                    setTextColor(Color.WHITE)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    setPadding(dp(14), 0, 0, 0)
                }

                card.addView(progress, LinearLayout.LayoutParams(dp(28), dp(28)))
                card.addView(text, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

                val wrapper = LinearLayout(this).apply {
                    gravity = Gravity.CENTER
                    setPadding(dp(24), dp(24), dp(24), dp(24))
                    addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
                    setOnClickListener {
                        val now = System.currentTimeMillis()
                        if (now - lastTapAtMs > 1800L) tapCount = 0
                        lastTapAtMs = now
                        tapCount++
                        if (tapCount >= 9) {
                            tapCount = 0
                            cancelActiveSession()
                        }
                    }
                }

                wm.addView(wrapper, params)
                overlayView = wrapper
                overlayStatusText = text
            } catch (_: Throwable) {
            }
        }
    }

    private fun updateOverlay(status: String) {
        mainHandler.post { overlayStatusText?.text = status }
    }

    private fun hideOverlay() {
        mainHandler.post {
            try {
                overlayView?.let { windowManager?.removeView(it) }
            } catch (_: Throwable) {
            } finally {
                overlayView = null
                overlayStatusText = null
            }
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    companion object {
        @Volatile
        var instance: UssdAccessibilityService? = null

        @Volatile
        var isExpectingUssdResponse: Boolean = false

        @Volatile
        var pendingLocalDialCode: String = ""

        @Volatile
        var pendingBankId: String = ""

        @Volatile
        var listener: Listener? = null
    }
}
