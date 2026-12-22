package com.cbe.cbebirrtransfer.kotlin.data

data class ServiceCardSpec(
    val id: String,
    val titleEn: String,
    val titleAm: String,
    val descEn: String = "",
    val descAm: String = "",
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.AM) titleAm else titleEn
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.AM) descAm else descEn
}

object I18n {
    fun t(lang: AppLanguage, en: String, am: String): String =
        if (lang == AppLanguage.AM) am else en

    val upperServices = listOf(
        ServiceCardSpec("linked_bank", "Linked Bank\nAcct", "የተገናኘ\nባንክ ሂሳብ"),
        ServiceCardSpec("send_money", "Send Money", "ገንዘብ ላክ"),
        ServiceCardSpec("to_cbe", "To CBE Acct", "ወደ ባንክ ሂሳብ"),
        ServiceCardSpec("air_time", "Air Time", "የአየር ሰዓት"),
        ServiceCardSpec("cash_out", "Cash Out", "ገንዘብ ማውጫ"),
        ServiceCardSpec("airtime_pkg", "Airtime\nPackage", "የአየር ሰዓት\nጥቅል"),
        ServiceCardSpec("scheduled_pay", "Scheduled\nPay", "የተቀጠረ\nክፍያ"),
        ServiceCardSpec("magic_pay", "MagicPay", "ማጂክ ፔይ"),
    )

    val lowerServices = listOf(
        ServiceCardSpec("other_banks", "Transfer To\nOther Banks", "ወደ ሌሎች\nባንኮች"),
        ServiceCardSpec("other_wallet", "Other Wallet &\nMicro Finance", "ወደ ሌላ ዋሌት እና\nማይክሮ ፋይናንስ"),
        ServiceCardSpec("merchant", "Pay for\nMerchant", "ለነጋዴ\nክፈል"),
        ServiceCardSpec("fuel_pay", "Fuel Pay", "የነዳጅ ክፍያ"),
        ServiceCardSpec("condominium", "Condominium\nRepayment", "የኮንዶሚኒየም\nክፍያ"),
        ServiceCardSpec("money_request", "Money\nRequest", "የገንዘብ\nጥያቄ"),
        ServiceCardSpec("location", "Location", "አድራሻ"),
        ServiceCardSpec("play_win", "Play and\nWin", "ይጫወቱ\nይሸለሙ"),
    )

    val payCards = listOf(
        ServiceCardSpec("pay_bill", "Pay Bill", "ክፍያ ይፈጽሙ", "To pay your school, entertainment and governmental utilities.", "የትምህርት ቤት፣ የመዝናኛ እና የመንግስት አገልግሎት ክፍያዎችን ለመፈጸም።"),
        ServiceCardSpec("traffic_penalty", "Traffic Penalty", "የትራፊክ ቅጣት", "To pay your traffic penalty please use this section.", "የትራፊክ ቅጣትዎን ለመክፈል እባክዎ ይህንን ክፍል ይጠቀሙ።"),
        ServiceCardSpec("electricity", "Electricity", "መብራት", "To settle your electric bill utility use this section.", "የመብራት ቢል ክፍያዎን ለመፈጸም ይህንን ክፍል ይጠቀሙ።"),
        ServiceCardSpec("water_supply", "Water Supply", "ውሃ", "To close your monthly household water consumption.", "ወርሃዊ የቤት ውሃ አገልግሎት ክፍያዎን ለመክፈል።"),
        ServiceCardSpec("telecom", "Telecom", "ቴሌኮም", "Pay your monthly, daily or yearly telecom usage bill.", "ወርሃዊ፣ ዕለታዊ ወይም ዓመታዊ የቴሌኮም ክፍያ ለመክፈል።"),
        ServiceCardSpec("taxi", "Taxi", "ታክሲ", "Taxi association's payment.", "የታክሲ ማህበራት ክፍያ።"),
        ServiceCardSpec("fundraising", "Fundraising", "የበጎ አድራጎት እርዳታ", "Donate and support non-profit organizations.", "ለተቸገሩ ይለግሱ፤ ትርፋማ ያልሆኑ ድርጅቶችን ይርዱ።"),
    )

    val cbeBejeCards = listOf(
        ServiceCardSpec("micro_saving", "Micro Saving", "ማይክሮ ቁጠባ", "Save money and earn 7% interest.", "ገንዘብ ይቆጥቡ እና 7% ወለድ ያግኙ።"),
        ServiceCardSpec("micro_loan", "Micro Loan", "ማይክሮ ብድር", "Let's assist to process a micro loan easily.", "ማይክሮ ብድር በቀላሉ እንዲያገኙ እንርዳዎት።"),
        ServiceCardSpec("fixed_saving", "Fixed Saving", "ቋሚ ቁጠባ", "Earn more interest (8%+) by saving using CBEBirr.", "ሲቢኢ ብርን በመጠቀም 8%+ ወለድ ያግኙ።"),
    )

    val miniApps = listOf(
        ServiceCardSpec("henon", "Henon School Pay", "ሄኖን ት/ቤት ክፍያ"),
        ServiceCardSpec("entoto", "Entoto Park Run", "እንጦጦ ፓርክ ሩጫ"),
        ServiceCardSpec("etre", "ETRE", "ኢትሬ (ETRE)"),
        ServiceCardSpec("commercepal", "Commercepal", "ኮመርስፓል"),
        ServiceCardSpec("seregela", "SeregelaGebeya", "ሰረገላ ገበያ"),
        ServiceCardSpec("digital_equb", "Digital Equb", "ዲጂታል እቁብ"),
        ServiceCardSpec("equb", "eQUB", "ኢ-እቁብ"),
        ServiceCardSpec("get_rest", "Get Rest", "ጌት ሬስት"),
        ServiceCardSpec("ichereta", "iChereta", "አይጨረታ"),
        ServiceCardSpec("kelal", "Kelal Gateway", "ቀላል ጌትዌይ"),
        ServiceCardSpec("hello_equb", "Hello Equb", "ሄሎ እቁብ"),
        ServiceCardSpec("qetero", "Qetero", "ቀጠሮ"),
        ServiceCardSpec("ethio_sport", "Ethio Sport", "ኢትዮ ስፖርት"),
        ServiceCardSpec("virtual_equb", "Virtual Equb", "ቨርቹዋል እቁብ"),
        ServiceCardSpec("cbe_coop", "CBE Cooperative", "ሲቢኢ የሰራተኞች ማህበር"),
        ServiceCardSpec("atrip", "A-Trip", "ኤ-ትሪፕ"),
        ServiceCardSpec("adey", "Adey School", "አደይ ትምህርት ቤት"),
        ServiceCardSpec("moteregna", "Moteregna", "ሞተረኛ ዴሊቨሪ"),
        ServiceCardSpec("aabte", "AABTE", "ኤኤቢቲኢ"),
        ServiceCardSpec("filmbet", "Filmbet", "ፊልም ቤት"),
    )

    val othersRows = listOf(
        ServiceCardSpec("all_balances", "All Balances", "ሁሉም ቀሪ ሂሳቦች"),
        ServiceCardSpec("exchange_rate", "Exchange Rate", "የምንዛሪ ተመን"),
        ServiceCardSpec("language", "Change Language", "ቋንቋ ቀይር"),
        ServiceCardSpec("ussd_profiles", "USSD Settings", "USSD ማስተካከያ"),
        ServiceCardSpec("change_pin", "Change PIN", "ፒን ቀይር"),
        ServiceCardSpec("accessibility", "Accessibility Setup", "Accessibility ፍቃድ"),
        ServiceCardSpec("server_sync", "Sync with Server", "ከሰርቨር ጋር አመሳስል"),
        ServiceCardSpec("about_us", "About Us", "ስለ እኛ"),
        ServiceCardSpec("faq", "FAQ", "ተደጋጋሚ ጥያቄዎች"),
        ServiceCardSpec("contact_us", "Contact Us", "ያግኙን"),
    )
}
