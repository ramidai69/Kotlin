package com.cbe.cbebirrtransfer.kotlin.ui.navigation

object AppRoutes {
    const val SPLASH = "splash"
    const val PHONE_LOGIN = "phone_login"
    const val PIN_ENTRY = "pin_entry"
    const val HOME = "home"
    const val TRANSFER = "transfer/{mode}"
    const val PAY = "pay"
    const val CBE_BEJE = "cbe_beje"
    const val MINI_APPS = "mini_apps"
    const val OTHERS = "others"
    const val RECEIPT_LIST = "receipts"
    const val RECEIPT_DETAIL = "receipt_detail"
    const val MESSAGES = "messages"

    fun transfer(modeId: String): String = "transfer/$modeId"
}
