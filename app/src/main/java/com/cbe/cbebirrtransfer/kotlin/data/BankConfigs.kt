package com.cbe.cbebirrtransfer.kotlin.data

import android.net.Uri

object BankConfigs {
    val DEFAULT_CBE_PROFILE = UssdProfileItem(
        id = "ussd-default-cbe",
        label = "CBEBirr Default (*847*1*2*)",
        template = "*847*1*2*{account}#",
        isDefault = true,
    )

    val SAFARICOM_CBE_PROFILE = UssdProfileItem(
        id = "ussd-safaricom-cbe",
        label = "Safaricom M-PESA (*733*3*1*1*)",
        template = "*733*3*1*1*{account}*{amount}#",
    )

    val DEFAULT_PHONE_PROFILE = UssdProfileItem(
        id = "ussd-default-phone",
        label = "Send Money Default (*847*1*1*)",
        template = "*847*1*1*{phone}#",
        isDefault = true,
    )

    val TELEBIRR_PHONE_PROFILE = UssdProfileItem(
        id = "ussd-telebirr-phone",
        label = "Telebirr (*127*2*1*1*)",
        template = "*127*2*1*1*{phone}#",
    )

    val DEFAULT_WALLET_PROFILE = UssdProfileItem(
        id = "ussd-default-wallet",
        label = "Auto Per-Wallet (*127# / *733#)",
        template = "*127*2*1*1*{phone}#",
        isDefault = true,
    )

    val DEFAULT_BANK_PROFILE = UssdProfileItem(
        id = "ussd-cbebirr-bank",
        label = "CBEBirr Per-Bank (*847#)",
        template = "*847*1*4*{bankMenuPath}*{account}#",
        isDefault = true,
    )

    val BANKS: List<BankUssdConfig> = listOf(
        // Page 1
        BankUssdConfig("abay", "Abay Bank", "ዓባይ ባንክ", true, 9, 2, "ዓባይ|አባይ|abay", true, 1, 1, "1", "abay|ዓባይ|አባይ", "*847*1*4*1*{account}#", 10, 18, "1000123456789", "*733*3*1*99*9*{account}*5#"),
        BankUssdConfig("addis_intl", "Addis International Bank", "አዲስ ኢንተርናሽናል ባንክ", true, 14, 3, "አዲስ|addis", true, 2, 1, "2", "addis|አዲስ", "*847*1*4*2*{account}#", 9, 18, "0012345678901", "*733*3*1*99*99*14*{account}*5#"),
        BankUssdConfig("ahadu", "Ahadu Bank", "አሀዱ ባንክ", false, 0, 0, "አሀዱ|አሐዱ|ahadu", true, 3, 1, "3", "ahadu|አሀዱ|አሐዱ", "*847*1*4*3*{account}#", 8, 16, "1000123456789", "*847*1*4*3*{account}#"),
        BankUssdConfig("amhara", "Amhara Bank", "አማራ ባንክ", true, 4, 1, "አማራ|amhara", true, 4, 1, "4", "amhara|አማራ", "*847*1*4*4*{account}#", 10, 16, "1000123456789", "*733*3*1*4*{account}*5#"),
        BankUssdConfig("awash", "Awash Bank", "አዋሽ ባንክ", true, 2, 1, "አዋሽ|awash", true, 5, 1, "5", "awash|አዋሽ", "*847*1*4*5*{account}#", 10, 18, "014251536119300", "*733*3*1*2*{account}*5#"),
        BankUssdConfig("abyssinia", "Bank of Abyssinia", "አቢሲኒያ ባንክ", true, 3, 1, "አቢሲኒያ|abyssinia", true, 6, 1, "6", "abyssinia|አቢሲኒያ", "*847*1*4*6*{account}#", 8, 16, "123456789", "*733*3*1*3*{account}*5#"),
        BankUssdConfig("berhan", "Berhan Bank", "ብርሃን ባንክ", true, 7, 2, "ብርሃን|berhan", true, 7, 1, "7", "berhan|ብርሃን|ብርሀን", "*847*1*4*7*{account}#", 10, 16, "1000123456789", "*733*3*1*99*7*{account}*5#"),
        // Page 2
        BankUssdConfig("bunna", "Bunna Bank", "ቡና ባንክ", true, 11, 3, "ቡና|bunna", true, 1, 2, "8*1", "bunna|ቡና", "*847*1*4*8*1*{account}#", 10, 16, "1000123456789", "*733*3*1*99*99*11*{account}*5#"),
        BankUssdConfig("cooperative_oromia", "Cooperative Bank of Oromia", "የኦሮሚያ ህብረት ስራ ባንክ", false, 0, 0, "cooperative|coop|ህብረት ስራ", true, 2, 2, "8*2", "cooperative|coop|ህብረት ስራ", "*847*1*4*8*2*{account}#", 10, 16, "1000123456789", "*847*1*4*8*2*{account}#"),
        BankUssdConfig("dashen", "Dashen Bank", "ዳሽን ባንክ", true, 5, 1, "ዳሽን|dashen", true, 3, 2, "8*3", "dashen|ዳሽን", "*847*1*4*8*3*{account}#", 10, 16, "5012345678901", "*733*3*1*5*{account}*5#"),
        BankUssdConfig("debub_global", "Global Bank Ethiopia", "ደቡብ ግሎባል ባንክ", false, 0, 0, "debub|global|ደቡብ", true, 4, 2, "8*4", "debub|global|ደቡብ", "*847*1*4*8*4*{account}#", 8, 16, "1000123456789", "*847*1*4*8*4*{account}#"),
        BankUssdConfig("enat", "Enat Bank", "እናት ባንክ", true, 13, 3, "እናት|enat", true, 5, 2, "8*5", "enat|እናት", "*847*1*4*8*5*{account}#", 10, 18, "0012345678901", "*733*3*1*99*99*13*{account}*5#"),
        BankUssdConfig("gada", "Gadaa Bank", "ገዳ ባንክ", false, 0, 0, "geda|gada|ገዳ", true, 6, 2, "8*6", "geda|gada|ገዳ", "*847*1*4*8*6*{account}#", 8, 16, "1000123456789", "*847*1*4*8*6*{account}#"),
        // Page 3
        BankUssdConfig("goh_betoch", "Goh Betoch Bank", "ጎህ ቤቶች ባንክ", false, 0, 0, "goh betoch|goh|ጎህ", true, 1, 3, "8*7*1", "goh betoch|goh|ጎህ", "*847*1*4*8*7*1*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*1*{account}#"),
        BankUssdConfig("hibret", "Hibret Bank", "ኅብረት ባንክ", true, 10, 2, "ኅብረት|ህብረት|hibret|united", true, 2, 3, "8*7*2", "hibret|united|ኅብረት|ህብረት", "*847*1*4*8*7*2*{account}#", 10, 18, "1000123456789", "*733*3*1*99*10*{account}*5#"),
        BankUssdConfig("hijira", "Hijra Bank", "ሂጅራ ባንክ", false, 0, 0, "hijira|hijra|ሂጅራ", true, 3, 3, "8*7*3", "hijira|hijra|ሂጅራ", "*847*1*4*8*7*3*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*3*{account}#"),
        BankUssdConfig("nib", "Nib International Bank", "ንብ ባንክ", false, 0, 0, "nib|ንብ", true, 4, 3, "8*7*4", "nib|ንብ", "*847*1*4*8*7*4*{account}#", 10, 16, "1000123456789", "*847*1*4*8*7*4*{account}#"),
        BankUssdConfig("oromia", "Oromia Bank", "ኦሮሚያ ባንክ", false, 0, 0, "oromia bank|oromia|ኦሮሚያ ባንክ", true, 5, 3, "8*7*5", "oromia bank|oromia|ኦሮሚያ ባንክ", "*847*1*4*8*7*5*{account}#", 10, 16, "1000123456789", "*847*1*4*8*7*5*{account}#"),
        BankUssdConfig("lion", "Lion International Bank", "አንበሳ ባንክ", true, 8, 2, "አንበሳ|lion", true, 6, 3, "8*7*6", "lion|anbesa|አንበሳ", "*847*1*4*8*7*6*{account}#", 8, 16, "00123456789", "*733*3*1*99*8*{account}*5#"),
        // Page 4
        BankUssdConfig("tsedey", "Tsedey Bank", "ጸደይ ባንክ", false, 0, 0, "tseday|tsedey|ጸደይ|ፀደይ", true, 1, 4, "8*7*7*1", "tseday|tsedey|ጸደይ|ፀደይ", "*847*1*4*8*7*7*1*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*7*1*{account}#"),
        BankUssdConfig("tsehay", "Tsehay Bank", "ፀሀይ ባንክ", true, 15, 4, "ፀሀይ|ጸሀይ|ፀሐይ|tsehay", true, 2, 4, "8*7*7*2", "tsehay|ፀሀይ|ጸሀይ|ፀሐይ", "*847*1*4*8*7*7*2*{account}#", 10, 16, "1000123456789", "*733*3*1*99*99*99*15*{account}*5#"),
        BankUssdConfig("rammis", "Rammis Bank", "ራሚስ ባንክ", false, 0, 0, "rammis|ramis|ራሚስ", true, 3, 4, "8*7*7*3", "rammis|ramis|ራሚስ", "*847*1*4*8*7*7*3*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*7*3*{account}#"),
        BankUssdConfig("wegagen", "Wegagen Bank", "ወጋገን ባንክ", true, 6, 2, "ወጋገን|wegagen", true, 4, 4, "8*7*7*4", "wegagen|ወጋገን", "*847*1*4*8*7*7*4*{account}#", 10, 16, "0012345678901", "*733*3*1*99*6*{account}*5#"),
        BankUssdConfig("zamzam", "ZamZam Bank", "ዘምዘም ባንክ", true, 16, 4, "ዘምዘም|zamzam", true, 5, 4, "8*7*7*5", "zamzam|ዘምዘም", "*847*1*4*8*7*7*5*{account}#", 10, 16, "1000123456789", "*733*3*1*99*99*99*16*{account}*5#"),
        BankUssdConfig("zemen", "Zemen Bank", "ዘመን ባንክ", true, 12, 3, "ዘመን|zemen", true, 6, 4, "8*7*7*6", "zemen|ዘመን", "*847*1*4*8*7*7*6*{account}#", 10, 18, "1032410012345678", "*733*3*1*99*99*12*{account}*5#"),
        // Page 5
        BankUssdConfig("sahal", "Sahal Bank", "ሳሀል ባንክ", false, 0, 0, "sahal|ሳሀል|ሳሃል", true, 1, 5, "8*7*7*7*1", "sahal|ሳሀል|ሳሃል", "*847*1*4*8*7*7*7*1*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*7*7*1*{account}#"),
        BankUssdConfig("sidama", "Sidama Bank", "ሲዳማ ባንክ", false, 0, 0, "sidama|ሲዳማ", true, 2, 5, "8*7*7*7*2", "sidama|ሲዳማ", "*847*1*4*8*7*7*7*2*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*7*7*2*{account}#"),
        BankUssdConfig("siket", "Siket Bank", "ስኬት ባንክ", false, 0, 0, "siket|ስኬት", true, 3, 5, "8*7*7*7*3", "siket|ስኬት", "*847*1*4*8*7*7*7*3*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*7*7*3*{account}#"),
        BankUssdConfig("shabelle", "Shabelle Bank", "ሸበሌ ባንክ", false, 0, 0, "shabelle|shebelle|ሸበሌ", true, 4, 5, "8*7*7*7*4", "shabelle|shebelle|ሸበሌ", "*847*1*4*8*7*7*7*4*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*7*7*4*{account}#"),
        BankUssdConfig("omo", "Omo Bank", "ኦሞ ባንክ", false, 0, 0, "omo|ኦሞ", true, 5, 5, "8*7*7*7*5", "omo|ኦሞ", "*847*1*4*8*7*7*7*5*{account}#", 8, 16, "1000123456789", "*847*1*4*8*7*7*7*5*{account}#"),
    )

    val BANK_MAP: Map<String, BankUssdConfig> = BANKS.associateBy { it.bankId }

    val WALLETS: List<WalletOption> = listOf(
        WalletOption("wallet_telebirr", "telebirr", "ቴሌብር", "*127#", "09"),
        WalletOption("wallet_mpesa", "M-PESA", "ኤም-ፔሳ", "*733#", "07"),
        WalletOption("wallet_coopay_ebirr", "Coopay-Ebirr", "ኩፔይ-ኢብር", "*847#", "09"),
        WalletOption("wallet_ahadu_ebirr", "Ahadu E-Birr", "አሀዱ ኢ-ብር", "*847#", "09"),
        WalletOption("wallet_wegagen_ebirr", "Wegagen E-Birr", "ወጋገን ኢ-ብር", "*847#", "09"),
        WalletOption("wallet_nib_ebirr", "Nib E-Birr", "ንብ ኢ-ብር", "*847#", "09"),
        WalletOption("wallet_kacha_dfs", "Kacha", "ካቻ", "*847#", "09"),
        WalletOption("wallet_yaya", "YaYa Wallet", "ያያ ዋሌት", "*847#", "09"),
        WalletOption("wallet_sahay_pay", "Sahay Pay", "ሳሃይ ፔይ", "*847#", "09"),
        WalletOption("wallet_halal_pay", "Halal Pay", "ሀላል ፔይ", "*847#", "09"),
        WalletOption("wallet_amigos_saccos", "Amigos SACCOS", "አሚጎስ ሳኮስ", "*847#", "09"),
        WalletOption("wallet_kaafi_mf", "Kaafi Microfinance", "ካፊ ማይክሮፋይናንስ", "*847#", "09"),
    )

    fun buildUssdDialUri(
        template: String,
        target: String,
        amount: String,
        isDefault: Boolean,
        mode: TransferMode,
        bankId: String? = null,
    ): String {
        val bankCfg = bankId?.let { BANK_MAP[it] }
        val cleanTarget = target.trim()
        val cleanAmt = amount.trim()

        val rawResolved = if (isDefault || template.isBlank()) {
            when (mode) {
                TransferMode.OTHER_WALLETS -> {
                    if (bankId == "wallet_mpesa") "*733*99*5*1*$cleanTarget*5#"
                    else "*127*2*1*1*$cleanTarget#"
                }
                TransferMode.OTHER_BANKS -> {
                    val menuVal = (bankCfg?.cbe847MenuNumber ?: 5).toString()
                    val path847 = bankCfg?.cbe847MenuPath ?: menuVal
                    (bankCfg?.cbe847DefaultTemplate ?: "*847*1*4*{bankMenuPath}*{account}#")
                        .replace("{bankMenuPath}", path847, ignoreCase = true)
                        .replace("{bankMenu}", menuVal, ignoreCase = true)
                        .replace("{account}", cleanTarget, ignoreCase = true)
                }
                TransferMode.PHONE_NUMBER -> {
                    if (cleanAmt.isNotEmpty()) "*847*1*1*$cleanTarget*$cleanAmt#"
                    else "*847*1*1*$cleanTarget#"
                }
                TransferMode.CBE_ACCOUNT -> {
                    if (cleanAmt.isNotEmpty()) "*847*1*2*$cleanTarget*$cleanAmt#"
                    else "*847*1*2*$cleanTarget#"
                }
            }
        } else {
            var raw = template.trim().removePrefix("tel:").replace("%23", "#").replace(" ", "")
            if (mode == TransferMode.OTHER_BANKS) {
                if (raw.startsWith("*847")) {
                    val menuVal = (bankCfg?.cbe847MenuNumber ?: 5).toString()
                    val path847 = bankCfg?.cbe847MenuPath ?: menuVal
                    raw = raw
                        .replace("{bankMenuPath}", path847, ignoreCase = true)
                        .replace("{bankMenu}", menuVal, ignoreCase = true)
                } else {
                    val menuVal = (bankCfg?.mpesaMenuNumber ?: 2).toString()
                    val pagePrefix = if (bankCfg != null && bankCfg.mpesaPage > 1) {
                        List(bankCfg.mpesaPage - 1) { "99" }.joinToString("*") + "*$menuVal"
                    } else menuVal
                    raw = raw
                        .replace("{bankMenuPath}", pagePrefix, ignoreCase = true)
                        .replace("{bankMenu}", menuVal, ignoreCase = true)
                }
            }
            val amtValue = if (raw.startsWith("*733")) "5" else cleanAmt.ifEmpty { "5" }
            raw = raw
                .replace(Regex("\\{(phone(_?number)?|number|mobile|account(_?number)?|acc)}", RegexOption.IGNORE_CASE), cleanTarget)
                .replace(Regex("\\{(amount(_?birr)?|amt)}", RegexOption.IGNORE_CASE), amtValue)
            if (!raw.endsWith("#")) "$raw#" else raw
        }

        return "tel:${rawResolved.replace("#", Uri.encode("#"))}"
    }
}
