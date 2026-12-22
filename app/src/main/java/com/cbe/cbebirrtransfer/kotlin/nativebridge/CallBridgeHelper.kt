package com.cbe.cbebirrtransfer.kotlin.nativebridge

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.text.TextUtils
import com.cbe.cbebirrtransfer.kotlin.BuildConfig
import org.json.JSONArray
import org.json.JSONObject

object CallBridgeHelper {
    const val PREFS_NAME = "cbe_native_call_prefs"
    const val KEY_DEVICE_ID = "device_id"
    const val KEY_API_BASE = "api_base"
    const val KEY_SYNC_SNAPSHOT_JSON = "sync_snapshot_json"
    const val KEY_BANKING_EXTRAS_JSON = "banking_extras_json"
    const val KEY_PENDING_DIALER_TX_JSON = "pending_dialer_tx_json"
    const val KEY_USSD_RUNNER_APP = "ussd_runner_app_v1"
    val DIALER_STATE_URI: Uri = Uri.parse("content://com.cbe.cbebirrtransfer.kt.stateprovider/state")

    @Volatile
    private var ussdWakeLock: PowerManager.WakeLock? = null

    fun getDeviceId(ctx: Context): String =
        ctx.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_DEVICE_ID, "")
            .orEmpty()
            .trim()

    fun getApiBaseUrl(ctx: Context): String =
        ctx.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_API_BASE, BuildConfig.API_BASE_URL)
            .orEmpty()
            .trim()
            .trimEnd('/')
            .ifBlank { BuildConfig.API_BASE_URL }

    fun getSyncSnapshotJson(ctx: Context): String =
        ctx.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SYNC_SNAPSHOT_JSON, "")
            .orEmpty()

    fun getBankingExtrasJson(ctx: Context): String =
        ctx.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BANKING_EXTRAS_JSON, "")
            .orEmpty()

    fun saveDeviceMeta(ctx: Context, deviceId: String, apiBaseUrl: String) {
        val cleanBase = apiBaseUrl.trim().trimEnd('/').ifBlank { BuildConfig.API_BASE_URL }
        ctx.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DEVICE_ID, deviceId.trim())
            .putString(KEY_API_BASE, cleanBase)
            .apply()
        notifyStateChanged(ctx)
    }

    fun saveSyncSnapshot(ctx: Context, snapshotJson: String) {
        ctx.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SYNC_SNAPSHOT_JSON, snapshotJson)
            .apply()
        notifyStateChanged(ctx)
    }

    fun saveUssdRunnerApp(ctx: Context, runner: String?) {
        val normalized = if (runner.equals("dialer", ignoreCase = true)) "dialer" else "banking"
        ctx.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USSD_RUNNER_APP, normalized)
            .apply()
    }

    fun applyIncomingTxPayload(ctx: Context, payloadJson: String) {
        if (payloadJson.isBlank()) return
        try {
            val prefs = ctx.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existingRaw = prefs.getString(KEY_PENDING_DIALER_TX_JSON, "[]").orEmpty()
            val queue = JSONArray(existingRaw.ifBlank { "[]" })
            queue.put(JSONObject(payloadJson))
            prefs.edit().putString(KEY_PENDING_DIALER_TX_JSON, queue.toString()).apply()
            notifyStateChanged(ctx)
        } catch (_: Throwable) {
        }
    }

    fun notifyStateChanged(ctx: Context) {
        try {
            ctx.applicationContext.contentResolver.notifyChange(DIALER_STATE_URI, null)
        } catch (_: Throwable) {
        }
    }

    fun isUssdAccessibilityEnabled(ctx: Context): Boolean {
        return try {
            val expected = "${ctx.packageName}/${UssdAccessibilityService::class.java.name}"
            val enabled = Settings.Secure.getInt(
                ctx.contentResolver,
                Settings.Secure.ACCESSIBILITY_ENABLED,
                0,
            )
            if (enabled != 1) return false
            val services = Settings.Secure.getString(
                ctx.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ).orEmpty()
            val splitter = TextUtils.SimpleStringSplitter(':').apply { setString(services) }
            while (splitter.hasNext()) {
                if (splitter.next().equals(expected, ignoreCase = true)) return true
            }
            false
        } catch (_: Throwable) {
            false
        }
    }

    fun openAccessibilitySettings(ctx: Context) {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
        } catch (_: Throwable) {
        }
    }

    @Suppress("DEPRECATION")
    fun acquireUssdWakeLock(ctx: Context, timeoutMs: Long = 45_000L) {
        try {
            val pm = ctx.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            releaseUssdWakeLock()
            val wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "CBEBirrKotlin:Ussd")
            wl.setReferenceCounted(false)
            wl.acquire(timeoutMs.coerceIn(10_000L, 120_000L))
            ussdWakeLock = wl
        } catch (_: Throwable) {
        }
    }

    fun releaseUssdWakeLock() {
        try {
            ussdWakeLock?.let { if (it.isHeld) it.release() }
        } catch (_: Throwable) {
        } finally {
            ussdWakeLock = null
        }
    }
}
