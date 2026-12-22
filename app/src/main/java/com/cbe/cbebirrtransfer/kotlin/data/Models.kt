package com.cbe.cbebirrtransfer.kotlin.data

enum class AppLanguage(val code: String, val badge: String, val displayName: String) {
    EN("en", "EN", "English"),
    AM("am", "አማ", "አማርኛ"),
    ;

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code.equals("am", ignoreCase = true)) AM else EN
    }
}

enum class TransferMode(val id: String) {
    CBE_ACCOUNT("cbe_account"),
    PHONE_NUMBER("phone_number"),
    OTHER_BANKS("other_banks"),
    OTHER_WALLETS("other_wallets"),
}

data class UssdProfileItem(
    val id: String,
    val label: String,
    val template: String,
    val isDefault: Boolean = false,
)

data class BankUssdConfig(
    val bankId: String,
    val name: String,
    val amharicName: String,
    val mpesaSupported: Boolean,
    val mpesaMenuNumber: Int,
    val mpesaPage: Int,
    val nameHints: String,
    val cbe847Supported: Boolean,
    val cbe847MenuNumber: Int,
    val cbe847Page: Int,
    val cbe847MenuPath: String,
    val cbe847NameHints: String,
    val cbe847DefaultTemplate: String,
    val minAccountLength: Int,
    val maxAccountLength: Int,
    val sampleAccount: String,
    val defaultTemplate: String,
)

data class WalletOption(
    val id: String,
    val name: String,
    val amharicName: String,
    val shortCode: String,
    val hintPrefix: String = "09",
)

data class TransactionItem(
    val id: String,
    val ref: String,
    val orderId: String,
    val title: String,
    val txType: String, // "debit" or "credit"
    val amount: Double,
    val serviceCharge: Double = 0.0,
    val vat: Double = 0.0,
    val totalDeducted: Double = amount,
    val balanceAfter: Double = 0.0,
    val recipientName: String,
    val recipientAccount: String,
    val destBank: String = "",
    val transferLabel: String = "CBE",
    val reason: String = "",
    val status: String = "Completed",
    val dateFormatted: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
)

data class SavedRecipient(
    val id: String,
    val accountNumber: String,
    val accountName: String,
    val mode: String = "cbe_account",
    val bankId: String = "",
)

data class SmsItem(
    val id: String,
    val conversationId: String,
    val sender: String,
    val senderName: String,
    val text: String,
    val timestamp: String,
    val date: String,
    val isOutgoing: Boolean = false,
    val status: String = "delivered",
    val isBank: Boolean = false,
    val txnId: String = "",
    val amount: String = "",
    val receiptUrl: String = "",
)

data class ReceiptData(
    val ref: String,
    val orderId: String,
    val amount: Double,
    val serviceCharge: Double,
    val vat: Double,
    val totalPaid: Double,
    val dateDisplay: String,
    val receiverAccount: String,
    val receiverName: String,
    val senderName: String,
    val senderAccount: String,
    val bankName: String,
    val reason: String,
    val status: String = "Completed",
    val qrUrl: String = "",
)

data class ApkUpdateState(
    val status: String = "idle",
    val progress: Int = 0,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val message: String = "",
)

data class SyncResult(
    val ok: Boolean,
    val isLocked: Boolean = false,
    val lockMessage: String = "",
    val approvalStatus: String = "approved",
    val overrideApplied: Boolean = false,
    val balance: Double? = null,
    val rewardBalance: Double? = null,
    val userName: String? = null,
    val phoneNumber: String? = null,
    val userAccount: String? = null,
    val supportNumber: String? = null,
    val error: String? = null,
)

data class AppState(
    val deviceId: String = "",
    val apiBaseUrl: String = "",
    val language: AppLanguage = AppLanguage.EN,
    val userName: String = "CBEBirr Customer",
    val phoneNumber: String = "",
    val userAccount: String = "",
    val pin: String = "1234",
    val balance: Double = 500.0,
    val rewardBalance: Double = 500.0,
    val isBalanceShown: Boolean = true,
    val isRewardShown: Boolean = false,
    val isLocked: Boolean = false,
    val lockMessage: String = "",
    val approvalStatus: String = "approved",
    val supportNumber: String = "",
    val transactions: List<TransactionItem> = emptyList(),
    val savedRecipients: List<SavedRecipient> = emptyList(),
    val smsMessages: List<SmsItem> = emptyList(),
    val activeUssdProfileId: String = "ussd-default-cbe",
    val activePhoneUssdProfileId: String = "ussd-default-phone",
    val customUssdProfiles: List<UssdProfileItem> = emptyList(),
    val isSyncing: Boolean = false,
    val lastSyncMessage: String = "",
)
