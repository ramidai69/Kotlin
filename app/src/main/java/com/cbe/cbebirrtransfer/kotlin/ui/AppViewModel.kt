package com.cbe.cbebirrtransfer.kotlin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cbe.cbebirrtransfer.kotlin.CbeBirrApp
import com.cbe.cbebirrtransfer.kotlin.data.ApiClient
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.AppState
import com.cbe.cbebirrtransfer.kotlin.data.BankConfigs
import com.cbe.cbebirrtransfer.kotlin.data.ReceiptData
import com.cbe.cbebirrtransfer.kotlin.data.SavedRecipient
import com.cbe.cbebirrtransfer.kotlin.data.TransactionItem
import com.cbe.cbebirrtransfer.kotlin.data.TransferMode
import com.cbe.cbebirrtransfer.kotlin.data.UssdProfileItem
import com.cbe.cbebirrtransfer.kotlin.nativebridge.CallBridgeHelper
import com.cbe.cbebirrtransfer.kotlin.nativebridge.SelfApkUpdater
import com.cbe.cbebirrtransfer.kotlin.nativebridge.UssdAccessibilityService
import com.cbe.cbebirrtransfer.kotlin.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID

data class UssdLookupState(
    val isActive: Boolean = false,
    val statusMessage: String = "",
    val resolvedName: String = "",
    val errorMessage: String = "",
)

data class UpdateCheckResult(
    val versionName: String = "",
    val apkUrl: String = "",
    val notes: String = "",
    val checked: Boolean = false,
    val message: String = "",
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val store = (application as CbeBirrApp).localStore

    private val _state = MutableStateFlow(store.loadState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _selectedReceipt = MutableStateFlow<ReceiptData?>(null)
    val selectedReceipt: StateFlow<ReceiptData?> = _selectedReceipt.asStateFlow()

    private val _ussdState = MutableStateFlow(UssdLookupState())
    val ussdState: StateFlow<UssdLookupState> = _ussdState.asStateFlow()

    private val _updateCheck = MutableStateFlow(UpdateCheckResult())
    val updateCheck: StateFlow<UpdateCheckResult> = _updateCheck.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val apkUpdateState = SelfApkUpdater.state

    init {
        attachUssdListener()
        syncWithServer()
        refreshMessages()
    }

    private fun attachUssdListener() {
        UssdAccessibilityService.listener = object : UssdAccessibilityService.Listener {
            override fun onUssdStateChanged(message: String, status: String) {
                _ussdState.value = UssdLookupState(isActive = true, statusMessage = message)
            }

            override fun onUssdNameResolved(resolvedName: String, rawText: String) {
                _ussdState.value = UssdLookupState(
                    isActive = false,
                    statusMessage = "Verified",
                    resolvedName = resolvedName,
                )
            }

            override fun onUssdError(errorMessage: String) {
                _ussdState.value = UssdLookupState(
                    isActive = false,
                    errorMessage = errorMessage,
                )
            }

            override fun onUssdCancelled() {
                _ussdState.value = UssdLookupState(isActive = false)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        UssdAccessibilityService.listener = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearUssdState() {
        _ussdState.value = UssdLookupState()
    }

    fun resetUssdError() {
        _ussdState.update { it.copy(errorMessage = "") }
    }

    private fun persist(transform: (AppState) -> AppState) {
        _state.update { current ->
            val updated = transform(current)
            store.saveState(updated)
            pushNativeSnapshot(updated)
            updated
        }
    }

    private fun pushNativeSnapshot(s: AppState) {
        try {
            val snap = JSONObject().apply {
                put("deviceId", s.deviceId)
                put("userName", s.userName)
                put("phoneNumber", s.phoneNumber)
                put("userAccount", s.userAccount)
                put("balance", s.balance)
                put("rewardBalance", s.rewardBalance)
                put("appLang", s.language.code)
            }
            CallBridgeHelper.saveDeviceMeta(getApplication(), s.deviceId, s.apiBaseUrl)
            CallBridgeHelper.saveSyncSnapshot(getApplication(), snap.toString())
        } catch (_: Throwable) {
        }
    }

    fun savePhoneAndName(phone: String, name: String) {
        val normalized = Formatters.normalizePhone(phone)
        val safeName = name.trim().ifBlank { _state.value.userName.ifBlank { "CBEBirr Customer" } }
        persist {
            it.copy(
                phoneNumber = normalized,
                userName = safeName,
                userAccount = it.userAccount.ifBlank { normalized },
            )
        }
        syncWithServer()
    }

    fun verifyPin(enteredPin: String): Boolean {
        val currentPin = _state.value.pin.ifBlank { "1234" }
        return enteredPin == currentPin
    }

    fun changePin(oldPin: String, newPin: String): Boolean {
        if (!verifyPin(oldPin)) return false
        if (newPin.length != 4 || !newPin.all { it.isDigit() }) return false
        persist { it.copy(pin = newPin) }
        showToast("PIN updated successfully")
        return true
    }

    fun toggleBalanceVisibility() {
        persist { it.copy(isBalanceShown = !it.isBalanceShown) }
    }

    fun toggleRewardVisibility() {
        persist { it.copy(isRewardShown = !it.isRewardShown) }
    }

    fun setLanguage(lang: AppLanguage) {
        persist { it.copy(language = lang) }
        syncWithServer()
    }

    fun updateApiBaseUrl(url: String) {
        val clean = url.trim().trimEnd('/')
        if (!clean.startsWith("https://") && !clean.startsWith("http://")) {
            showToast("Server URL must start with https:// or http://")
            return
        }
        persist { it.copy(apiBaseUrl = clean) }
        showToast("Server URL saved")
        syncWithServer()
        refreshMessages()
    }

    fun allCbeProfiles(): List<UssdProfileItem> =
        listOf(BankConfigs.DEFAULT_CBE_PROFILE, BankConfigs.SAFARICOM_CBE_PROFILE) + _state.value.customUssdProfiles

    fun allPhoneProfiles(): List<UssdProfileItem> =
        listOf(BankConfigs.DEFAULT_PHONE_PROFILE, BankConfigs.TELEBIRR_PHONE_PROFILE) + _state.value.customUssdProfiles

    fun setActiveUssdProfile(profileId: String, forPhone: Boolean) {
        persist {
            if (forPhone) it.copy(activePhoneUssdProfileId = profileId)
            else it.copy(activeUssdProfileId = profileId)
        }
    }

    fun addCustomUssdProfile(label: String, template: String) {
        val cleanLabel = label.trim().ifBlank { "Custom USSD" }
        val cleanTpl = template.trim()
        if (cleanTpl.isBlank()) return
        val newItem = UssdProfileItem(
            id = "ussd-${UUID.randomUUID().toString().take(8)}",
            label = cleanLabel,
            template = cleanTpl,
            isDefault = false,
        )
        persist {
            it.copy(customUssdProfiles = it.customUssdProfiles + newItem)
        }
        showToast("USSD profile added")
    }

    fun deleteCustomUssdProfile(profileId: String) {
        persist { s ->
            s.copy(
                customUssdProfiles = s.customUssdProfiles.filterNot { it.id == profileId },
                activeUssdProfileId = if (s.activeUssdProfileId == profileId) BankConfigs.DEFAULT_CBE_PROFILE.id else s.activeUssdProfileId,
                activePhoneUssdProfileId = if (s.activePhoneUssdProfileId == profileId) BankConfigs.DEFAULT_PHONE_PROFILE.id else s.activePhoneUssdProfileId,
            )
        }
    }

    fun resolveDialUri(
        mode: TransferMode,
        target: String,
        amount: String,
        bankId: String? = null,
    ): String {
        val s = _state.value
        val activeProfile = when (mode) {
            TransferMode.PHONE_NUMBER -> allPhoneProfiles().firstOrNull { it.id == s.activePhoneUssdProfileId }
                ?: BankConfigs.DEFAULT_PHONE_PROFILE
            TransferMode.CBE_ACCOUNT -> allCbeProfiles().firstOrNull { it.id == s.activeUssdProfileId }
                ?: BankConfigs.DEFAULT_CBE_PROFILE
            TransferMode.OTHER_BANKS -> BankConfigs.DEFAULT_BANK_PROFILE
            TransferMode.OTHER_WALLETS -> BankConfigs.DEFAULT_WALLET_PROFILE
        }
        return BankConfigs.buildUssdDialUri(
            template = activeProfile.template,
            target = target,
            amount = amount,
            isDefault = activeProfile.isDefault,
            mode = mode,
            bankId = bankId,
        )
    }

    fun executeTransfer(
        mode: TransferMode,
        target: String,
        recipientName: String,
        amount: Double,
        reason: String,
        bankOrWalletName: String,
        bankId: String = "",
    ): ReceiptData? {
        val current = _state.value
        if (current.isLocked) {
            showToast(current.lockMessage.ifBlank { "Account is currently locked" })
            return null
        }
        if (amount <= 0.0) {
            showToast("Enter a valid amount")
            return null
        }
        val (serviceCharge, vat) = Formatters.calculateServiceCharge(
            amount = amount,
            isOtherBank = mode == TransferMode.OTHER_BANKS || mode == TransferMode.OTHER_WALLETS,
        )
        val totalDeducted = amount + serviceCharge + vat
        if (totalDeducted > current.balance) {
            showToast("Insufficient balance")
            return null
        }

        val now = System.currentTimeMillis()
        val ref = Formatters.generateTxnRef("FT")
        val orderId = Formatters.generateOrderId()
        val dateDisplay = Formatters.formatReceiptDate(now)
        val newBalance = (current.balance - totalDeducted).coerceAtLeast(0.0)
        val safeRecipient = recipientName.trim().ifBlank { target.trim() }
        val cleanReason = reason.trim().ifBlank { "Transfer" }
        val transferLabel = when (mode) {
            TransferMode.CBE_ACCOUNT -> "CBE"
            TransferMode.PHONE_NUMBER -> "CBEBirr"
            TransferMode.OTHER_BANKS -> bankOrWalletName.ifBlank { "Other Bank" }
            TransferMode.OTHER_WALLETS -> bankOrWalletName.ifBlank { "Wallet" }
        }
        val title = when (mode) {
            TransferMode.PHONE_NUMBER -> "Send Money"
            TransferMode.CBE_ACCOUNT -> "Transfer to CBE"
            TransferMode.OTHER_BANKS -> "Transfer to $transferLabel"
            TransferMode.OTHER_WALLETS -> "Transfer to $transferLabel"
        }

        val tx = TransactionItem(
            id = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            ref = ref,
            orderId = orderId,
            title = title,
            txType = "debit",
            amount = amount,
            serviceCharge = serviceCharge,
            vat = vat,
            totalDeducted = totalDeducted,
            balanceAfter = newBalance,
            recipientName = safeRecipient,
            recipientAccount = target.trim(),
            destBank = bankOrWalletName,
            transferLabel = transferLabel,
            reason = cleanReason,
            status = "Completed",
            dateFormatted = Formatters.formatTxDate(now),
            createdAtMs = now,
        )

        val receiptUrl = "${current.apiBaseUrl.trimEnd('/')}/r/$ref"
        val receipt = ReceiptData(
            ref = ref,
            orderId = orderId,
            amount = amount,
            serviceCharge = serviceCharge,
            vat = vat,
            totalPaid = totalDeducted,
            dateDisplay = dateDisplay,
            receiverAccount = target.trim(),
            receiverName = safeRecipient,
            senderName = current.userName.ifBlank { "CBEBirr Customer" },
            senderAccount = current.userAccount.ifBlank { current.phoneNumber },
            bankName = transferLabel,
            reason = cleanReason,
            status = "Completed",
            qrUrl = receiptUrl,
        )

        val updatedRecipients = buildList {
            add(
                SavedRecipient(
                    id = "rcp_${UUID.randomUUID().toString().take(8)}",
                    accountNumber = target.trim(),
                    accountName = safeRecipient,
                    mode = mode.id,
                    bankId = bankId,
                )
            )
            addAll(current.savedRecipients.filterNot { it.accountNumber == target.trim() && it.mode == mode.id })
        }.take(40)

        persist {
            it.copy(
                balance = newBalance,
                transactions = listOf(tx) + it.transactions,
                savedRecipients = updatedRecipients,
            )
        }
        _selectedReceipt.value = receipt

        // Push transaction + receipt to server asynchronously (keys stay on server)
        val snapshot = _state.value
        viewModelScope.launch {
            ApiClient.reportTransaction(snapshot, tx)
            ApiClient.saveReceipt(snapshot.apiBaseUrl, receipt)
        }

        return receipt
    }

    fun openReceiptFromTransaction(tx: TransactionItem) {
        val s = _state.value
        _selectedReceipt.value = ReceiptData(
            ref = tx.ref,
            orderId = tx.orderId.ifBlank { tx.ref },
            amount = tx.amount,
            serviceCharge = tx.serviceCharge,
            vat = tx.vat,
            totalPaid = if (tx.totalDeducted > 0.0) tx.totalDeducted else tx.amount,
            dateDisplay = tx.dateFormatted.ifBlank { Formatters.formatReceiptDate(tx.createdAtMs) },
            receiverAccount = tx.recipientAccount,
            receiverName = tx.recipientName,
            senderName = s.userName.ifBlank { "CBEBirr Customer" },
            senderAccount = s.userAccount.ifBlank { s.phoneNumber },
            bankName = tx.destBank.ifBlank { tx.transferLabel },
            reason = tx.reason.ifBlank { "Transfer" },
            status = tx.status.ifBlank { "Completed" },
            qrUrl = "${s.apiBaseUrl.trimEnd('/')}/r/${tx.ref}",
        )
    }

    fun syncWithServer() {
        val snapshot = _state.value
        if (snapshot.isSyncing) return
        _state.update { it.copy(isSyncing = true) }
        viewModelScope.launch {
            val res = ApiClient.syncDevice(snapshot)
            if (res.ok) {
                persist { current ->
                    current.copy(
                        isSyncing = false,
                        isLocked = res.isLocked,
                        lockMessage = res.lockMessage,
                        approvalStatus = res.approvalStatus,
                        balance = res.balance ?: current.balance,
                        rewardBalance = res.rewardBalance ?: current.rewardBalance,
                        userName = res.userName ?: current.userName,
                        phoneNumber = res.phoneNumber ?: current.phoneNumber,
                        userAccount = res.userAccount ?: current.userAccount,
                        supportNumber = res.supportNumber ?: current.supportNumber,
                        lastSyncMessage = "Synced",
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncMessage = res.error ?: "Offline mode",
                    )
                }
            }
        }
    }

    fun refreshMessages() {
        val snapshot = _state.value
        viewModelScope.launch {
            val list = ApiClient.fetchMessages(snapshot.apiBaseUrl, snapshot.deviceId)
            if (list.isNotEmpty()) {
                _state.update { it.copy(smsMessages = list) }
            }
        }
    }

    fun checkForAppUpdate() {
        val base = _state.value.apiBaseUrl
        viewModelScope.launch {
            val json = ApiClient.fetchApkVersion(base)
            if (json == null) {
                _updateCheck.value = UpdateCheckResult(checked = true, message = "Could not reach server")
                return@launch
            }
            val version = json.optString("versionName", json.optString("version", "")).trim()
            val url = json.optString("downloadUrl", json.optString("apkUrl", "")).trim()
            val notes = json.optString("notes", "").trim()
            val resolvedUrl = if (url.startsWith("/")) "${base.trimEnd('/')}$url" else url
            _updateCheck.value = UpdateCheckResult(
                versionName = version,
                apkUrl = resolvedUrl,
                notes = notes,
                checked = true,
                message = if (version.isNotBlank()) "Latest: v$version" else "App is up to date",
            )
        }
    }
}
