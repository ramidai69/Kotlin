package com.cbe.cbebirrtransfer.kotlin.data

import android.content.Context
import android.content.SharedPreferences
import com.cbe.cbebirrtransfer.kotlin.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LocalStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadState(): AppState {
        val deviceId = getOrCreateDeviceId()
        val apiBase = prefs.getString(KEY_API_BASE, BuildConfig.API_BASE_URL)
            ?.trim()
            ?.trimEnd('/')
            .orEmpty()
            .ifBlank { BuildConfig.API_BASE_URL }

        return AppState(
            deviceId = deviceId,
            apiBaseUrl = apiBase,
            language = AppLanguage.fromCode(prefs.getString(KEY_LANG, "en")),
            userName = prefs.getString(KEY_USER_NAME, "CBEBirr Customer").orEmpty().ifBlank { "CBEBirr Customer" },
            phoneNumber = prefs.getString(KEY_PHONE, "").orEmpty(),
            userAccount = prefs.getString(KEY_ACCOUNT, "").orEmpty(),
            pin = prefs.getString(KEY_PIN, "1234").orEmpty().ifBlank { "1234" },
            balance = prefs.getString(KEY_BALANCE, "500.0")?.toDoubleOrNull() ?: 500.0,
            rewardBalance = prefs.getString(KEY_REWARD, "500.0")?.toDoubleOrNull() ?: 500.0,
            isBalanceShown = prefs.getBoolean(KEY_BAL_SHOWN, true),
            isRewardShown = prefs.getBoolean(KEY_REWARD_SHOWN, false),
            isLocked = prefs.getBoolean(KEY_LOCKED, false),
            lockMessage = prefs.getString(KEY_LOCK_MSG, "").orEmpty(),
            approvalStatus = prefs.getString(KEY_APPROVAL, "approved").orEmpty(),
            supportNumber = prefs.getString(KEY_SUPPORT_NUMBER, "").orEmpty(),
            transactions = loadTransactions(),
            savedRecipients = loadRecipients(),
            activeUssdProfileId = prefs.getString(KEY_ACTIVE_USSD, BankConfigs.DEFAULT_CBE_PROFILE.id)
                ?: BankConfigs.DEFAULT_CBE_PROFILE.id,
            activePhoneUssdProfileId = prefs.getString(KEY_ACTIVE_PHONE_USSD, BankConfigs.DEFAULT_PHONE_PROFILE.id)
                ?: BankConfigs.DEFAULT_PHONE_PROFILE.id,
            customUssdProfiles = loadCustomUssdProfiles(),
        )
    }

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_ID, "").orEmpty().trim()
        if (existing.length >= 6) return existing
        val generated = "kt_${UUID.randomUUID().toString().replace("-", "").take(18)}"
        prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
        return generated
    }

    fun saveState(state: AppState) {
        prefs.edit()
            .putString(KEY_API_BASE, state.apiBaseUrl.trimEnd('/'))
            .putString(KEY_LANG, state.language.code)
            .putString(KEY_USER_NAME, state.userName)
            .putString(KEY_PHONE, state.phoneNumber)
            .putString(KEY_ACCOUNT, state.userAccount)
            .putString(KEY_PIN, state.pin)
            .putString(KEY_BALANCE, state.balance.toString())
            .putString(KEY_REWARD, state.rewardBalance.toString())
            .putBoolean(KEY_BAL_SHOWN, state.isBalanceShown)
            .putBoolean(KEY_REWARD_SHOWN, state.isRewardShown)
            .putBoolean(KEY_LOCKED, state.isLocked)
            .putString(KEY_LOCK_MSG, state.lockMessage)
            .putString(KEY_APPROVAL, state.approvalStatus)
            .putString(KEY_SUPPORT_NUMBER, state.supportNumber)
            .putString(KEY_ACTIVE_USSD, state.activeUssdProfileId)
            .putString(KEY_ACTIVE_PHONE_USSD, state.activePhoneUssdProfileId)
            .putString(KEY_TXS_JSON, encodeTransactions(state.transactions))
            .putString(KEY_RECIPIENTS_JSON, encodeRecipients(state.savedRecipients))
            .putString(KEY_CUSTOM_USSD_JSON, encodeUssdProfiles(state.customUssdProfiles))
            .apply()
    }

    private fun loadTransactions(): List<TransactionItem> {
        val raw = prefs.getString(KEY_TXS_JSON, "[]").orEmpty()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        TransactionItem(
                            id = o.optString("id"),
                            ref = o.optString("ref"),
                            orderId = o.optString("orderId", o.optString("ref")),
                            title = o.optString("title", "Transfer"),
                            txType = o.optString("txType", "debit"),
                            amount = o.optDouble("amount", 0.0),
                            serviceCharge = o.optDouble("serviceCharge", 0.0),
                            vat = o.optDouble("vat", 0.0),
                            totalDeducted = o.optDouble("totalDeducted", o.optDouble("amount", 0.0)),
                            balanceAfter = o.optDouble("balanceAfter", 0.0),
                            recipientName = o.optString("recipientName"),
                            recipientAccount = o.optString("recipientAccount"),
                            destBank = o.optString("destBank"),
                            transferLabel = o.optString("transferLabel", "CBE"),
                            reason = o.optString("reason"),
                            status = o.optString("status", "Completed"),
                            dateFormatted = o.optString("dateFormatted"),
                            createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeTransactions(list: List<TransactionItem>): String {
        val arr = JSONArray()
        list.take(150).forEach { tx ->
            arr.put(
                JSONObject().apply {
                    put("id", tx.id)
                    put("ref", tx.ref)
                    put("orderId", tx.orderId)
                    put("title", tx.title)
                    put("txType", tx.txType)
                    put("amount", tx.amount)
                    put("serviceCharge", tx.serviceCharge)
                    put("vat", tx.vat)
                    put("totalDeducted", tx.totalDeducted)
                    put("balanceAfter", tx.balanceAfter)
                    put("recipientName", tx.recipientName)
                    put("recipientAccount", tx.recipientAccount)
                    put("destBank", tx.destBank)
                    put("transferLabel", tx.transferLabel)
                    put("reason", tx.reason)
                    put("status", tx.status)
                    put("dateFormatted", tx.dateFormatted)
                    put("createdAtMs", tx.createdAtMs)
                }
            )
        }
        return arr.toString()
    }

    private fun loadRecipients(): List<SavedRecipient> {
        val raw = prefs.getString(KEY_RECIPIENTS_JSON, "[]").orEmpty()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        SavedRecipient(
                            id = o.optString("id"),
                            accountNumber = o.optString("accountNumber"),
                            accountName = o.optString("accountName"),
                            mode = o.optString("mode", "cbe_account"),
                            bankId = o.optString("bankId"),
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeRecipients(list: List<SavedRecipient>): String {
        val arr = JSONArray()
        list.take(80).forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("accountNumber", r.accountNumber)
                    put("accountName", r.accountName)
                    put("mode", r.mode)
                    put("bankId", r.bankId)
                }
            )
        }
        return arr.toString()
    }

    private fun loadCustomUssdProfiles(): List<UssdProfileItem> {
        val raw = prefs.getString(KEY_CUSTOM_USSD_JSON, "[]").orEmpty()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").trim()
                    val tpl = o.optString("template").trim()
                    if (id.isNotEmpty() && tpl.isNotEmpty()) {
                        add(UssdProfileItem(id, o.optString("label", "Custom USSD"), tpl, false))
                    }
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeUssdProfiles(list: List<UssdProfileItem>): String {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("label", p.label)
                    put("template", p.template)
                }
            )
        }
        return arr.toString()
    }

    companion object {
        private const val PREFS_NAME = "cbe_kotlin_app_store"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_API_BASE = "api_base_url"
        private const val KEY_LANG = "app_lang"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_PHONE = "phone_number"
        private const val KEY_ACCOUNT = "user_account"
        private const val KEY_PIN = "user_pin"
        private const val KEY_BALANCE = "balance"
        private const val KEY_REWARD = "reward_balance"
        private const val KEY_BAL_SHOWN = "balance_shown"
        private const val KEY_REWARD_SHOWN = "reward_shown"
        private const val KEY_LOCKED = "is_locked"
        private const val KEY_LOCK_MSG = "lock_message"
        private const val KEY_APPROVAL = "approval_status"
        private const val KEY_SUPPORT_NUMBER = "support_number"
        private const val KEY_ACTIVE_USSD = "active_ussd_id"
        private const val KEY_ACTIVE_PHONE_USSD = "active_phone_ussd_id"
        private const val KEY_TXS_JSON = "transactions_json"
        private const val KEY_RECIPIENTS_JSON = "recipients_json"
        private const val KEY_CUSTOM_USSD_JSON = "custom_ussd_json"
    }
}
