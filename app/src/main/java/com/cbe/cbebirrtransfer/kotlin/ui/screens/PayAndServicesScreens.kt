package com.cbe.cbebirrtransfer.kotlin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cbe.cbebirrtransfer.kotlin.BuildConfig
import com.cbe.cbebirrtransfer.kotlin.data.ApkUpdateState
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.AppState
import com.cbe.cbebirrtransfer.kotlin.data.I18n
import com.cbe.cbebirrtransfer.kotlin.data.ServiceCardSpec
import com.cbe.cbebirrtransfer.kotlin.data.UssdProfileItem
import com.cbe.cbebirrtransfer.kotlin.nativebridge.CallBridgeHelper
import com.cbe.cbebirrtransfer.kotlin.nativebridge.SelfApkUpdater
import com.cbe.cbebirrtransfer.kotlin.ui.UpdateCheckResult
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeHeaderBar
import com.cbe.cbebirrtransfer.kotlin.ui.components.ServiceGridTile
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeCard
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGold
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGreen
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
fun PayScreen(
    language: AppLanguage,
    onServiceMessage: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        CbeHeaderBar(
            title = I18n.t(language, "Pay Bills & Utilities", "ክፍያዎች እና ቢሎች"),
            subtitle = I18n.t(language, "Fast & secure Ethiopian utility payments", "ፈጣን እና አስተማማኝ ክፍያዎች"),
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(I18n.payCards, key = { it.id }) { card ->
                FeatureCardRow(
                    spec = card,
                    lang = language,
                    icon = payIconFor(card.id),
                    onClick = { onServiceMessage("${card.title(language)} — ready for bill integration") },
                )
            }
        }
    }
}

@Composable
fun CbeBejeScreen(
    language: AppLanguage,
    onServiceMessage: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        CbeHeaderBar(
            title = I18n.t(language, "CBEBeje Financial Services", "ሲቢኢ በጄ የፋይናንስ አገልግሎቶች"),
            subtitle = I18n.t(language, "Micro saving, loans & fixed deposits", "ቁጠባ እና ብድር"),
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(I18n.cbeBejeCards, key = { it.id }) { card ->
                FeatureCardRow(
                    spec = card,
                    lang = language,
                    icon = when (card.id) {
                        "micro_saving" -> Icons.Rounded.Savings
                        "micro_loan" -> Icons.Rounded.AccountBalanceWallet
                        else -> Icons.Rounded.TrendingUp
                    },
                    iconBg = Color(0xFFFFF8E1),
                    iconTint = Color(0xFF9C6D00),
                    onClick = { onServiceMessage("${card.title(language)} — coming soon") },
                )
            }
        }
    }
}

@Composable
fun MiniAppsScreen(
    language: AppLanguage,
    onServiceMessage: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        CbeHeaderBar(
            title = I18n.t(language, "Mini Apps", "ሚኒ አፕስ"),
            subtitle = I18n.t(language, "Partner services inside CBEBirr", "የአጋር አገልግሎቶች"),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CbeCard,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    I18n.miniApps.chunked(4).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            rowItems.forEach { spec ->
                                ServiceGridTile(
                                    title = spec.title(language),
                                    icon = Icons.Rounded.Apps,
                                    onClick = { onServiceMessage("${spec.title(language)} — mini app placeholder") },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OthersScreen(
    state: AppState,
    cbeProfiles: List<UssdProfileItem>,
    phoneProfiles: List<UssdProfileItem>,
    updateCheck: UpdateCheckResult,
    apkUpdateState: ApkUpdateState,
    onSetLanguage: (AppLanguage) -> Unit,
    onChangePin: (oldPin: String, newPin: String) -> Boolean,
    onSetActiveUssd: (id: String, forPhone: Boolean) -> Unit,
    onAddUssdProfile: (label: String, template: String) -> Unit,
    onDeleteUssdProfile: (id: String) -> Unit,
    onUpdateServerUrl: (String) -> Unit,
    onSync: () -> Unit,
    onCheckUpdate: () -> Unit,
    onServiceMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val lang = state.language
    val accessibilityOn = CallBridgeHelper.isUssdAccessibilityEnabled(context)

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showUssdDialog by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showBalanceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        CbeHeaderBar(
            title = I18n.t(lang, "Others & Settings", "ሌሎች እና ማስተካከያዎች"),
            subtitle = "v${BuildConfig.APP_VERSION_NAME} • ${state.deviceId.take(12)}",
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CbeCard,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = state.userName.ifBlank { "CBEBirr Customer" },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CbeInk,
                    )
                    Text(
                        text = "${state.phoneNumber.ifBlank { "No phone set" }} • ${state.lastSyncMessage.ifBlank { "Ready" }}",
                        fontSize = 12.sp,
                        color = CbeMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Server: ${state.apiBaseUrl}",
                        fontSize = 11.sp,
                        color = CbePurple,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CbeCard,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = I18n.t(lang, "All Balances", "ሁሉም ቀሪ ሂሳቦች"),
                        subtitle = "ETB ${Formatters.formatMoney(state.balance)}",
                        onClick = { showBalanceDialog = true },
                    )
                    HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Rounded.Language,
                        title = I18n.t(lang, "Change Language", "ቋንቋ ቀይር"),
                        subtitle = lang.displayName,
                        onClick = { showLanguageDialog = true },
                    )
                    HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Rounded.Dialpad,
                        title = I18n.t(lang, "USSD Settings & Profiles", "USSD ማስተካከያ"),
                        subtitle = I18n.t(lang, "Configure *847#, *127#, *733# templates", "USSD ኮዶችን ያስተካክሉ"),
                        onClick = { showUssdDialog = true },
                    )
                    HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Rounded.Lock,
                        title = I18n.t(lang, "Change PIN", "ፒን ቀይር"),
                        subtitle = I18n.t(lang, "Update your 4-digit app PIN", "ባለ 4 አሃዝ ፒንዎን ይቀይሩ"),
                        onClick = { showPinDialog = true },
                    )
                    HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Rounded.Security,
                        title = I18n.t(lang, "Accessibility Setup", "Accessibility ፍቃድ"),
                        subtitle = if (accessibilityOn) {
                            I18n.t(lang, "Enabled — ready for USSD verification", "ነቅቷል — ዝግጁ ነው")
                        } else {
                            I18n.t(lang, "Disabled — tap to enable", "አልነቃም — ለማንቃት ይንኩ")
                        },
                        subtitleColor = if (accessibilityOn) CbeGreen else CbeRed,
                        onClick = { CallBridgeHelper.openAccessibilitySettings(context) },
                    )
                    HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Rounded.Sync,
                        title = I18n.t(lang, "Server API URL & Sync", "ሰርቨር አድራሻ እና ማመሳሰል"),
                        subtitle = if (state.isSyncing) "Syncing..." else I18n.t(lang, "Tap to configure server URL", "ሰርቨር አድራሻ ያስተካክሉ"),
                        onClick = { showServerDialog = true },
                    )
                    HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Rounded.SystemUpdate,
                        title = I18n.t(lang, "Check for App Update", "አዲስ ዝመና ፈልግ"),
                        subtitle = updateCheck.message.ifBlank {
                            if (apkUpdateState.status != "idle") apkUpdateState.message
                            else "Current: v${BuildConfig.APP_VERSION_NAME}"
                        },
                        onClick = onCheckUpdate,
                    )
                }
            }

            if (updateCheck.apkUrl.isNotBlank()) {
                Button(
                    onClick = { SelfApkUpdater.startUpdate(context, updateCheck.apkUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = CbePurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (apkUpdateState.status == "downloading") {
                            "Downloading ${apkUpdateState.progress}%..."
                        } else {
                            "Download & Install v${updateCheck.versionName}"
                        },
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CbeCard,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Rounded.Info,
                        title = I18n.t(lang, "About Us", "ስለ እኛ"),
                        subtitle = "Commercial Bank of Ethiopia • Kotlin Edition",
                        onClick = { onServiceMessage("CBEBirr Plus Native Kotlin v${BuildConfig.APP_VERSION_NAME}") },
                    )
                    HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Rounded.Help,
                        title = I18n.t(lang, "FAQ", "ተደጋጋሚ ጥያቄዎች"),
                        subtitle = I18n.t(lang, "All API keys remain securely on the server", "ሁሉም API ቁልፎች በሰርቨር ላይ ይቀመጣሉ"),
                        onClick = { onServiceMessage("Server keys never ship inside the APK.") },
                    )
                    HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.5f))
                    SettingsRow(
                        icon = Icons.Rounded.SupportAgent,
                        title = I18n.t(lang, "Contact Us", "ያግኙን"),
                        subtitle = state.supportNumber.ifBlank { "951 (CBE Call Center)" },
                        onClick = { onServiceMessage("CBE Support: ${state.supportNumber.ifBlank { "951" }}") },
                    )
                }
            }
        }
    }

    if (showBalanceDialog) {
        AlertDialog(
            onDismissRequest = { showBalanceDialog = false },
            containerColor = CbeCard,
            title = { Text(I18n.t(lang, "All Balances", "ሁሉም ቀሪ ሂሳቦች"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${I18n.t(lang, "Main Balance", "ዋና ቀሪ ሂሳብ")}: ETB ${Formatters.formatMoney(state.balance)}", fontWeight = FontWeight.Bold, color = CbePurpleDark)
                    Text("${I18n.t(lang, "Reward Balance", "ሽልማት")}: ETB ${Formatters.formatMoney(state.rewardBalance)}", color = CbeInk)
                }
            },
            confirmButton = {
                TextButton(onClick = { showBalanceDialog = false }) { Text("OK") }
            },
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = CbeCard,
            title = { Text(I18n.t(lang, "Select Language", "ቋንቋ ይምረጡ"), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    AppLanguage.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetLanguage(option)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(option.displayName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (option == lang) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CbeGreen)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
        )
    }

    if (showPinDialog) {
        var oldPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var pinErr by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = CbeCard,
            title = { Text(I18n.t(lang, "Change PIN", "ፒን ቀይር"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { oldPin = it.filter { c -> c.isDigit() }.take(4); pinErr = "" },
                        label = { Text(I18n.t(lang, "Current PIN", "የአሁኑ ፒን")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(4); pinErr = "" },
                        label = { Text(I18n.t(lang, "New 4-digit PIN", "አዲስ ባለ 4 አሃዝ ፒን")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                    )
                    if (pinErr.isNotEmpty()) Text(pinErr, color = CbeRed, fontSize = 12.sp)
                }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text(I18n.t(lang, "Cancel", "ሰርዝ")) } },
            confirmButton = {
                Button(
                    onClick = {
                        if (onChangePin(oldPin, newPin)) showPinDialog = false
                        else pinErr = I18n.t(lang, "Check old PIN and enter 4 digits", "የአሁኑን ፒን እና 4 አሃዞች ያረጋግጡ")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CbePurple),
                ) { Text(I18n.t(lang, "Save", "አስቀምጥ")) }
            },
        )
    }

    if (showServerDialog) {
        var urlInput by remember { mutableStateOf(state.apiBaseUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            containerColor = CbeCard,
            title = { Text(I18n.t(lang, "Server API Base URL", "የሰርቨር አድራሻ"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = I18n.t(
                            lang,
                            "All API keys stay safely on your server. Enter your deployed Next.js backend URL.",
                            "ሁሉም API ቁልፎች በሰርቨር ላይ ይቀመጣሉ።",
                        ),
                        fontSize = 12.sp,
                        color = CbeMuted,
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("https://...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    onSync()
                    showServerDialog = false
                }) { Text(I18n.t(lang, "Sync Now", "አሁን አመሳስል")) }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateServerUrl(urlInput)
                        showServerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CbePurple),
                ) { Text(I18n.t(lang, "Save", "አስቀምጥ")) }
            },
        )
    }

    if (showUssdDialog) {
        var label by remember { mutableStateOf("") }
        var template by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showUssdDialog = false },
            containerColor = CbeCard,
            title = { Text(I18n.t(lang, "USSD Profiles", "USSD መገለጫዎች"), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(I18n.t(lang, "CBE Account Profile", "የሲቢኢ ሂሳብ USSD"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CbePurpleDark)
                    cbeProfiles.forEach { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSetActiveUssd(p.id, false) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(p.template, fontSize = 11.sp, color = CbeMuted)
                            }
                            if (p.id == state.activeUssdProfileId) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CbeGreen, modifier = Modifier.size(18.dp))
                            }
                            if (!p.isDefault && state.customUssdProfiles.any { it.id == p.id }) {
                                IconButton(onClick = { onDeleteUssdProfile(p.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CbeRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = CbePurpleBorder)
                    Text(I18n.t(lang, "Phone Transfer Profile", "የስልክ ዝውውር USSD"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CbePurpleDark)
                    phoneProfiles.forEach { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSetActiveUssd(p.id, true) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(p.template, fontSize = 11.sp, color = CbeMuted)
                            }
                            if (p.id == state.activePhoneUssdProfileId) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CbeGreen, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    HorizontalDivider(color = CbePurpleBorder)
                    Text(I18n.t(lang, "Add Custom USSD", "አዲስ USSD ጨምር"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = template,
                        onValueChange = { template = it },
                        label = { Text("Template (e.g. *847*1*2*{account}#)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = {
                            if (template.isNotBlank()) {
                                onAddUssdProfile(label, template)
                                label = ""
                                template = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(I18n.t(lang, "Add Profile", "ጨምር"))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUssdDialog = false }) { Text("Done") }
            },
        )
    }
}

@Composable
private fun FeatureCardRow(
    spec: ServiceCardSpec,
    lang: AppLanguage,
    icon: ImageVector,
    iconBg: Color = CbePurpleSoft,
    iconTint: Color = CbePurple,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CbeCard,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(spec.title(lang), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CbeInk)
                val desc = spec.desc(lang)
                if (desc.isNotBlank()) {
                    Text(desc, fontSize = 12.sp, color = CbeMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = CbeMuted)
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    subtitleColor: Color = CbeMuted,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CbePurpleSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = CbePurple, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CbeInk)
            Text(subtitle, fontSize = 11.sp, color = subtitleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = CbeGold, modifier = Modifier.size(20.dp))
    }
}

private fun payIconFor(id: String): ImageVector = when (id) {
    "traffic_penalty" -> Icons.Rounded.DirectionsCar
    "electricity" -> Icons.Rounded.Bolt
    "water_supply" -> Icons.Rounded.WaterDrop
    "telecom" -> Icons.Rounded.PhoneAndroid
    "taxi" -> Icons.Rounded.LocalTaxi
    "fundraising" -> Icons.Rounded.VolunteerActivism
    else -> Icons.Rounded.ReceiptLong
}
