package com.cbe.cbebirrtransfer.kotlin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.AppState
import com.cbe.cbebirrtransfer.kotlin.data.BankConfigs
import com.cbe.cbebirrtransfer.kotlin.data.BankUssdConfig
import com.cbe.cbebirrtransfer.kotlin.data.I18n
import com.cbe.cbebirrtransfer.kotlin.data.TransferMode
import com.cbe.cbebirrtransfer.kotlin.data.WalletOption
import com.cbe.cbebirrtransfer.kotlin.ui.UssdLookupState
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeHeaderBar
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeSpinnerRing
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeCard
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGreen
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGreenSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeInk
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeMuted
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurple
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleBorder
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleDark
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeRed
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeSurface
import com.cbe.cbebirrtransfer.kotlin.util.Formatters

@Composable
fun TransferFlowScreen(
    mode: TransferMode,
    state: AppState,
    ussdState: UssdLookupState,
    onBack: () -> Unit,
    onDialUssdLookup: (target: String, amount: String, bankId: String?) -> Unit,
    onClearUssdError: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onExecuteTransfer: (
        target: String,
        recipientName: String,
        amount: Double,
        reason: String,
        bankOrWalletName: String,
        bankId: String,
    ) -> Boolean,
) {
    val lang = state.language
    var selectedBank by remember { mutableStateOf<BankUssdConfig?>(BankConfigs.BANKS.firstOrNull { it.bankId == "awash" } ?: BankConfigs.BANKS.first()) }
    var selectedWallet by remember { mutableStateOf<WalletOption?>(BankConfigs.WALLETS.first()) }
    var showBankPicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var targetInput by remember { mutableStateOf("") }
    var recipientName by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var reasonInput by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf("") }

    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }

    LaunchedEffect(ussdState.resolvedName) {
        if (ussdState.resolvedName.isNotBlank()) {
            recipientName = ussdState.resolvedName
            formError = ""
        }
    }

    val title = when (mode) {
        TransferMode.PHONE_NUMBER -> I18n.t(lang, "Send Money", "ገንዘብ ላክ")
        TransferMode.CBE_ACCOUNT -> I18n.t(lang, "To CBE Account", "ወደ ሲቢኢ ሂሳብ")
        TransferMode.OTHER_BANKS -> I18n.t(lang, "Transfer to Other Banks", "ወደ ሌሎች ባንኮች")
        TransferMode.OTHER_WALLETS -> I18n.t(lang, "Other Wallet & MFI", "ወደ ሌላ ዋሌት")
    }

    val targetLabel = when (mode) {
        TransferMode.PHONE_NUMBER, TransferMode.OTHER_WALLETS -> I18n.t(lang, "Phone Number", "ስልክ ቁጥር")
        TransferMode.CBE_ACCOUNT -> I18n.t(lang, "CBE Account Number", "የሲቢኢ ሂሳብ ቁጥር")
        TransferMode.OTHER_BANKS -> I18n.t(lang, "Bank Account Number", "የባንክ ሂሳብ ቁጥር")
    }

    val bankOrWalletName = when (mode) {
        TransferMode.CBE_ACCOUNT -> "Commercial Bank of Ethiopia"
        TransferMode.PHONE_NUMBER -> "CBEBirr Wallet"
        TransferMode.OTHER_BANKS -> selectedBank?.name ?: "Other Bank"
        TransferMode.OTHER_WALLETS -> selectedWallet?.name ?: "telebirr"
    }

    val selectedId = when (mode) {
        TransferMode.OTHER_BANKS -> selectedBank?.bankId.orEmpty()
        TransferMode.OTHER_WALLETS -> selectedWallet?.id.orEmpty()
        else -> ""
    }

    val amountValue = amountInput.toDoubleOrNull() ?: 0.0
    val (serviceCharge, vat) = Formatters.calculateServiceCharge(
        amount = amountValue,
        isOtherBank = mode == TransferMode.OTHER_BANKS || mode == TransferMode.OTHER_WALLETS,
    )
    val totalDebit = amountValue + serviceCharge + vat
    val recentForMode = state.savedRecipients.filter { it.mode == mode.id }.take(8)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        CbeHeaderBar(
            title = title,
            subtitle = I18n.t(
                lang,
                "Balance: ETB ${Formatters.formatMoney(state.balance)}",
                "ቀሪ ሂሳብ፡ ${Formatters.formatMoney(state.balance)} ብር",
            ),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Bank or wallet selector
            if (mode == TransferMode.OTHER_BANKS || mode == TransferMode.OTHER_WALLETS) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CbeCard,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            searchQuery = ""
                            showBankPicker = true
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CbePurpleSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (mode == TransferMode.OTHER_BANKS) Icons.Rounded.AccountBalance else Icons.Rounded.Wallet,
                                contentDescription = null,
                                tint = CbePurple,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = I18n.t(
                                    lang,
                                    if (mode == TransferMode.OTHER_BANKS) "Destination Bank" else "Destination Wallet",
                                    if (mode == TransferMode.OTHER_BANKS) "የባንክ ምርጫ" else "የዋሌት ምርጫ",
                                ),
                                fontSize = 11.sp,
                                color = CbeMuted,
                            )
                            Text(
                                text = if (mode == TransferMode.OTHER_BANKS) {
                                    if (lang == AppLanguage.AM) selectedBank?.amharicName ?: bankOrWalletName else bankOrWalletName
                                } else {
                                    if (lang == AppLanguage.AM) selectedWallet?.amharicName ?: bankOrWalletName else bankOrWalletName
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = CbeInk,
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = CbeMuted)
                    }
                }
            }

            // Recent saved recipients
            if (recentForMode.isNotEmpty()) {
                Column {
                    Text(
                        text = I18n.t(lang, "Recent Recipients", "የቅርብ ጊዜ ተቀባዮች"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CbeMuted,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        recentForMode.forEach { rcp ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = CbeCard,
                                modifier = Modifier
                                    .border(1.dp, CbePurpleBorder, RoundedCornerShape(20.dp))
                                    .clickable {
                                        targetInput = rcp.accountNumber
                                        recipientName = rcp.accountName
                                        if (mode == TransferMode.OTHER_BANKS && rcp.bankId.isNotBlank()) {
                                            BankConfigs.BANK_MAP[rcp.bankId]?.let { selectedBank = it }
                                        } else if (mode == TransferMode.OTHER_WALLETS && rcp.bankId.isNotBlank()) {
                                            BankConfigs.WALLETS.firstOrNull { it.id == rcp.bankId }?.let { selectedWallet = it }
                                        }
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = CbePurple, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = rcp.accountName.ifBlank { rcp.accountNumber },
                                        fontSize = 12.sp,
                                        color = CbeInk,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Input form card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CbeCard,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = {
                            targetInput = it.filter { ch -> ch.isDigit() }.take(18)
                            formError = ""
                        },
                        label = { Text(targetLabel) },
                        placeholder = {
                            Text(
                                when (mode) {
                                    TransferMode.PHONE_NUMBER -> "09XXXXXXXX"
                                    TransferMode.OTHER_WALLETS -> "${selectedWallet?.hintPrefix ?: "09"}XXXXXXXX"
                                    TransferMode.CBE_ACCOUNT -> "1000XXXXXXXXX"
                                    TransferMode.OTHER_BANKS -> selectedBank?.sampleAccount ?: "1000XXXXXXXXX"
                                }
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (mode == TransferMode.PHONE_NUMBER || mode == TransferMode.OTHER_WALLETS) {
                                    Icons.Rounded.PhoneAndroid
                                } else {
                                    Icons.Rounded.AccountBalance
                                },
                                contentDescription = null,
                                tint = CbePurple,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CbePurple,
                            unfocusedBorderColor = CbePurpleBorder,
                            focusedLabelColor = CbePurple,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (targetInput.length < 7) {
                                    formError = I18n.t(lang, "Enter account/phone number first", "መጀመሪያ ሂሳብ/ስልክ ቁጥር ያስገቡ")
                                } else {
                                    formError = ""
                                    onClearUssdError()
                                    onDialUssdLookup(targetInput, amountInput, selectedId.ifBlank { null })
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CbePurple),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = I18n.t(lang, "Verify via USSD", "በ USSD አረጋግጥ"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    if (ussdState.isActive) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CbePurpleSoft,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CbeSpinnerRing(size = 24.dp, strokeWidth = 2.5.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = ussdState.statusMessage.ifBlank { "Checking recipient name..." },
                                    fontSize = 12.sp,
                                    color = CbePurpleDark,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }

                    if (ussdState.resolvedName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CbeGreenSoft,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CbeGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${I18n.t(lang, "Verified", "ተረጋግጧል")}: ${ussdState.resolvedName}",
                                    fontSize = 12.sp,
                                    color = CbeGreen,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    if (ussdState.errorMessage.isNotBlank()) {
                        Text(
                            text = ussdState.errorMessage,
                            fontSize = 12.sp,
                            color = CbeRed,
                        )
                    }

                    OutlinedTextField(
                        value = recipientName,
                        onValueChange = { recipientName = it.take(52) },
                        label = { Text(I18n.t(lang, "Recipient Full Name", "የተቀባዩ ሙሉ ስም")) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = CbePurple)
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CbePurple,
                            unfocusedBorderColor = CbePurpleBorder,
                            focusedLabelColor = CbePurple,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() || it == '.' }
                            if (clean.count { it == '.' } <= 1) {
                                amountInput = clean.take(12)
                                formError = ""
                            }
                        },
                        label = { Text(I18n.t(lang, "Amount (ETB)", "መጠን (ብር)")) },
                        placeholder = { Text("0.00") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CbePurple,
                            unfocusedBorderColor = CbePurpleBorder,
                            focusedLabelColor = CbePurple,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = reasonInput,
                        onValueChange = { reasonInput = it.take(60) },
                        label = { Text(I18n.t(lang, "Reason / Note (Optional)", "ምክንያት (አማራጭ)")) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CbePurple,
                            unfocusedBorderColor = CbePurpleBorder,
                            focusedLabelColor = CbePurple,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Summary card
            if (amountValue > 0.0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CbePurpleSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SummaryRow(I18n.t(lang, "Transfer Amount", "የዝውውር መጠን"), "ETB ${Formatters.formatMoney(amountValue)}")
                        SummaryRow(I18n.t(lang, "Service Charge", "የአገልግሎት ክፍያ"), "ETB ${Formatters.formatMoney(serviceCharge)}")
                        SummaryRow(I18n.t(lang, "VAT (15%)", "ቫት (15%)"), "ETB ${Formatters.formatMoney(vat)}")
                        HorizontalDivider(color = CbePurpleBorder)
                        SummaryRow(
                            I18n.t(lang, "Total Deduction", "ጠቅላላ ተቀናሽ"),
                            "ETB ${Formatters.formatMoney(totalDebit)}",
                            bold = true,
                        )
                    }
                }
            }

            if (formError.isNotEmpty()) {
                Text(text = formError, color = CbeRed, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            Button(
                onClick = {
                    when {
                        targetInput.length < 7 -> formError = I18n.t(lang, "Enter a valid account or phone number", "ትክክለኛ ሂሳብ ወይም ስልክ ቁጥር ያስገቡ")
                        amountValue <= 0.0 -> formError = I18n.t(lang, "Enter a valid transfer amount", "ትክክለኛ መጠን ያስገቡ")
                        totalDebit > state.balance -> formError = I18n.t(lang, "Insufficient balance", "በቂ ቀሪ ሂሳብ የለም")
                        else -> {
                            formError = ""
                            pinInput = ""
                            pinError = ""
                            showPinDialog = true
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CbePurple),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = I18n.t(lang, "Confirm & Transfer", "አረጋግጥ እና ላክ"),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    // Bank / Wallet picker dialog
    if (showBankPicker) {
        AlertDialog(
            onDismissRequest = { showBankPicker = false },
            containerColor = CbeCard,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (mode == TransferMode.OTHER_BANKS) {
                            I18n.t(lang, "Select Bank", "ባንክ ይምረጡ")
                        } else {
                            I18n.t(lang, "Select Wallet", "ዋሌት ይምረጡ")
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                    IconButton(onClick = { showBankPicker = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(I18n.t(lang, "Search...", "ፈልግ...")) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        if (mode == TransferMode.OTHER_BANKS) {
                            val filtered = BankConfigs.BANKS.filter {
                                searchQuery.isBlank() ||
                                    it.name.contains(searchQuery, ignoreCase = true) ||
                                    it.amharicName.contains(searchQuery, ignoreCase = true)
                            }
                            items(filtered, key = { it.bankId }) { bank ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedBank = bank
                                            showBankPicker = false
                                        }
                                        .padding(vertical = 12.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = CbePurple, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bank.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CbeInk)
                                        Text(bank.amharicName, fontSize = 11.sp, color = CbeMuted)
                                    }
                                    if (selectedBank?.bankId == bank.bankId) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CbeGreen, modifier = Modifier.size(18.dp))
                                    }
                                }
                                HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                            }
                        } else {
                            val filtered = BankConfigs.WALLETS.filter {
                                searchQuery.isBlank() ||
                                    it.name.contains(searchQuery, ignoreCase = true) ||
                                    it.amharicName.contains(searchQuery, ignoreCase = true)
                            }
                            items(filtered, key = { it.id }) { wallet ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedWallet = wallet
                                            showBankPicker = false
                                        }
                                        .padding(vertical = 12.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Wallet, contentDescription = null, tint = CbePurple, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(wallet.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CbeInk)
                                        Text("${wallet.amharicName} • ${wallet.shortCode}", fontSize = 11.sp, color = CbeMuted)
                                    }
                                    if (selectedWallet?.id == wallet.id) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CbeGreen, modifier = Modifier.size(18.dp))
                                    }
                                }
                                HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            },
            confirmButton = {},
        )
    }

    // PIN confirmation dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = CbeCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = CbePurple)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = I18n.t(lang, "Confirm Transfer PIN", "የዝውውር ፒን ያረጋግጡ"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = I18n.t(
                            lang,
                            "Sending ETB ${Formatters.formatMoney(amountValue)} to ${recipientName.ifBlank { targetInput }} ($bankOrWalletName)",
                            "${Formatters.formatMoney(amountValue)} ብር ወደ ${recipientName.ifBlank { targetInput }} ($bankOrWalletName)",
                        ),
                        fontSize = 13.sp,
                        color = CbeMuted,
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it.filter { ch -> ch.isDigit() }.take(4)
                            pinError = ""
                        },
                        label = { Text(I18n.t(lang, "4-Digit PIN", "ባለ 4 አሃዝ ፒን")) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (pinError.isNotEmpty()) {
                        Text(pinError, color = CbeRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text(I18n.t(lang, "Cancel", "ሰርዝ"))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!onVerifyPin(pinInput)) {
                            pinError = I18n.t(lang, "Incorrect PIN", "የተሳሳተ ፒን")
                        } else {
                            showPinDialog = false
                            onExecuteTransfer(
                                targetInput,
                                recipientName,
                                amountValue,
                                reasonInput,
                                bankOrWalletName,
                                selectedId,
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CbePurple),
                ) {
                    Text(I18n.t(lang, "Send Now", "አሁን ላክ"))
                }
            },
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontSize = if (bold) 14.sp else 12.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) CbeInk else CbeMuted,
        )
        Text(
            text = value,
            fontSize = if (bold) 14.sp else 12.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = if (bold) CbePurpleDark else CbeInk,
        )
    }
}
