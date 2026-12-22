package com.cbe.cbebirrtransfer.kotlin.data

import android.os.Build
import com.cbe.cbebirrtransfer.kotlin.BuildConfig
import com.cbe.cbebirrtransfer.kotlin.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Pure HTTPS client talking to your Next.js backend (/api/...).
 * No secret API keys live in this APK — all keys stay exclusively on the server.
 */
object ApiClient {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun cleanBase(url: String): String =
        url.trim().trimEnd('/').ifBlank { BuildConfig.API_BASE_URL }

    suspend fun syncDevice(state: AppState): SyncResult = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("deviceId", state.deviceId)
                put("deviceName", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
                put("platform", "android-apk")
                put("appVersion", BuildConfig.APP_VERSION_NAME)
                put("userName", state.userName)
                put("phoneNumber", state.phoneNumber)
                put("userAccount", state.userAccount)
                put("balance", state.balance)
                put("rewardBalance", state.rewardBalance)
                put("appLang", state.language.code)
                put("isBalanceShown", state.isBalanceShown)
                put("isRewardShown", state.isRewardShown)
                put("hasBanking", true)
            }
            val request = Request.Builder()
                .url("${cleanBase(state.apiBaseUrl)}/api/device/sync")
                .header("x-device-id", state.deviceId)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    return@withContext SyncResult(ok = false, error = "HTTP ${res.code}")
                }
                val json = JSONObject(body.ifBlank { "{}" })
                val overrideObj = json.optJSONObject("remoteOverride")
                SyncResult(
                    ok = true,
                    isLocked = json.optBoolean("locked", false),
                    lockMessage = json.optString("lockMessage", ""),
                    approvalStatus = json.optString("approvalStatus", "approved"),
                    overrideApplied = overrideObj != null,
                    balance = overrideObj?.takeIf { it.has("balance") }?.optDouble("balance"),
                    rewardBalance = overrideObj?.takeIf { it.has("rewardBalance") }?.optDouble("rewardBalance"),
                    userName = overrideObj?.optString("userName")?.takeIf { it.isNotBlank() },
                    phoneNumber = overrideObj?.optString("phoneNumber")?.takeIf { it.isNotBlank() },
                    userAccount = overrideObj?.optString("userAccount")?.takeIf { it.isNotBlank() },
                    supportNumber = json.optString("supportNumber").takeIf { it.isNotBlank() },
                )
            }
        } catch (e: Throwable) {
            SyncResult(ok = false, error = e.message ?: "Network unavailable")
        }
    }

    suspend fun reportTransaction(state: AppState, tx: TransactionItem): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject().apply {
                    put("txId", tx.id)
                    put("deviceId", state.deviceId)
                    put("deviceName", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
                    put("platform", "android-apk")
                    put("appVersion", BuildConfig.APP_VERSION_NAME)
                    put("senderName", state.userName)
                    put("senderPhone", state.phoneNumber)
                    put("senderAccount", state.userAccount)
                    put("title", tx.title)
                    put("txType", tx.txType)
                    put("amount", tx.amount)
                    put("totalDeducted", tx.totalDeducted)
                    put("balanceAfter", tx.balanceAfter)
                    put("recipientName", tx.recipientName)
                    put("recipientAccount", tx.recipientAccount)
                    put("destBank", tx.destBank)
                    put("transferLabel", tx.transferLabel)
                    put("ref", tx.ref)
                    put("reason", tx.reason)
                    put("status", tx.status)
                }
                val req = Request.Builder()
                    .url("${cleanBase(state.apiBaseUrl)}/api/device/tx")
                    .header("x-device-id", state.deviceId)
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
                client.newCall(req).execute().use { it.isSuccessful }
            } catch (_: Throwable) {
                false
            }
        }

    suspend fun saveReceipt(baseUrl: String, receipt: ReceiptData): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject().apply {
                    put("ref", receipt.ref)
                    put("orderId", receipt.orderId)
                    put("amt", Formatters.formatMoney(receipt.amount).replace(",", ""))
                    put("date", receipt.dateDisplay)
                    put("rec", receipt.receiverAccount)
                    put("name", receipt.receiverName)
                    put("user", receipt.senderName)
                    put("acc", receipt.senderAccount)
                    put("bank", receipt.bankName)
                    put("reason", receipt.reason)
                    put("status", receipt.status)
                    put("serviceCharge", Formatters.formatMoney(receipt.serviceCharge).replace(",", ""))
                    put("vat", Formatters.formatMoney(receipt.vat).replace(",", ""))
                    put("totalPaidAmount", Formatters.formatMoney(receipt.totalPaid).replace(",", ""))
                }
                val req = Request.Builder()
                    .url("${cleanBase(baseUrl)}/api/receipt/save")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
                client.newCall(req).execute().use { it.isSuccessful }
            } catch (_: Throwable) {
                false
            }
        }

    suspend fun fetchMessages(baseUrl: String, deviceId: String): List<SmsItem> =
        withContext(Dispatchers.IO) {
            try {
                val encodedId = URLEncoder.encode(deviceId, "UTF-8")
                val req = Request.Builder()
                    .url("${cleanBase(baseUrl)}/api/sms/messages?deviceId=$encodedId")
                    .header("x-device-id", deviceId)
                    .get()
                    .build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return@withContext emptyList()
                    val root = JSONObject(res.body?.string().orEmpty().ifBlank { "{}" })
                    val arr = root.optJSONArray("messages") ?: return@withContext emptyList()
                    buildList {
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            add(
                                SmsItem(
                                    id = o.optString("id"),
                                    conversationId = o.optString("conversationId", "CBEBirr"),
                                    sender = o.optString("sender", "CBEBirr"),
                                    senderName = o.optString("senderName", "CBEBirr"),
                                    text = o.optString("text"),
                                    timestamp = o.optString("timestamp"),
                                    date = o.optString("date"),
                                    isOutgoing = o.optBoolean("isOutgoing", false),
                                    status = o.optString("status", "delivered"),
                                    isBank = o.optBoolean("isBank", false),
                                    txnId = o.optString("txnId"),
                                    amount = o.optString("amount"),
                                    receiptUrl = o.optString("receiptUrl"),
                                )
                            )
                        }
                    }
                }
            } catch (_: Throwable) {
                emptyList()
            }
        }

    suspend fun fetchApkVersion(baseUrl: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("${cleanBase(baseUrl)}/api/apk-status?t=${System.currentTimeMillis()}")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) null else JSONObject(res.body?.string().orEmpty().ifBlank { "{}" })
            }
        } catch (_: Throwable) {
            null
        }
    }
}
