package com.cbe.cbebirrtransfer.kotlin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.AppState
import com.cbe.cbebirrtransfer.kotlin.data.I18n
import com.cbe.cbebirrtransfer.kotlin.data.TransactionItem
import com.cbe.cbebirrtransfer.kotlin.data.TransferMode
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeBrandLogo
import com.cbe.cbebirrtransfer.kotlin.ui.components.ServiceGridTile
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeCard
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGold
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGreen
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGreenSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeInk
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeMuted
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurple
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleBorder
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleBright
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleDark
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeRed
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeRedSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeSurface
import com.cbe.cbebirrtransfer.kotlin.util.Formatters

@Composable
fun HomeScreen(
    state: AppState,
    onToggleBalance: () -> Unit,
    onToggleReward: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSync: () -> Unit,
    onOpenTransfer: (TransferMode) -> Unit,
    onOpenReceipts: () -> Unit,
    onOpenReceipt: (TransactionItem) -> Unit,
    onOpenMessages: () -> Unit,
    onServiceMessage: (String) -> Unit,
) {
    val lang = state.language

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface)
            .verticalScroll(rememberScrollState()),
    ) {
        // Purple hero balance header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(CbePurpleDark, CbePurple, CbePurpleBright))
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CbeBrandLogo(size = 38.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = I18n.t(lang, "Welcome", "እንኳን ደህና መጡ"),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                        )
                        Text(
                            text = state.userName.ifBlank { "CBEBirr Customer" },
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.clickable(onClick = onToggleLanguage),
                    ) {
                        Text(
                            text = lang.badge,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    IconButton(onClick = onOpenMessages) {
                        Icon(Icons.Rounded.Sms, contentDescription = "Messages", tint = Color.White)
                    }
                    IconButton(onClick = onSync) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Sync", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Balance card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = I18n.t(lang, "Balance (ETB)", "ቀሪ ሂሳብ (ብር)"),
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 12.sp,
                                )
                                Text(
                                    text = if (state.isBalanceShown) {
                                        Formatters.formatMoney(state.balance)
                                    } else {
                                        "••••••"
                                    },
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            IconButton(onClick = onToggleBalance) {
                                Icon(
                                    imageVector = if (state.isBalanceShown) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = "Toggle balance",
                                    tint = Color.White,
                                )
                            }
                        }

                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.padding(vertical = 8.dp),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = I18n.t(lang, "Reward: ", "ሽልማት፡ "),
                                    color = CbeGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = if (state.isRewardShown) {
                                        "ETB ${Formatters.formatMoney(state.rewardBalance)}"
                                    } else {
                                        "••••"
                                    },
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Icon(
                                imageVector = if (state.isRewardShown) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = "Toggle reward",
                                tint = CbeGold,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable(onClick = onToggleReward),
                            )
                        }
                    }
                }
            }
        }

        // Upper service grid (Send Money, To CBE Acct, etc.)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CbeCard,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
                val items = I18n.upperServices
                items.chunked(4).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { spec ->
                            ServiceGridTile(
                                title = spec.title(lang),
                                icon = iconForService(spec.id),
                                onClick = {
                                    when (spec.id) {
                                        "send_money" -> onOpenTransfer(TransferMode.PHONE_NUMBER)
                                        "to_cbe" -> onOpenTransfer(TransferMode.CBE_ACCOUNT)
                                        else -> onServiceMessage("${spec.title(lang).replace('\n', ' ')} — coming soon")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Quick action banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CbePurpleSoft,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clickable(onClick = onOpenReceipts),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CbePurple),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = I18n.t(lang, "Receipts & Transactions", "ደረሰኞች እና እንቅስቃሴዎች"),
                        color = CbeInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = I18n.t(lang, "View, verify QR & share PDF receipts", "ደረሰኞችን ይመልከቱ እና PDF ያጋሩ"),
                        color = CbeMuted,
                        fontSize = 12.sp,
                    )
                }
                Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = CbePurple, modifier = Modifier.size(24.dp))
            }
        }

        // Lower service grid (Other Banks, Other Wallets, etc.)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CbeCard,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
                val items = I18n.lowerServices
                items.chunked(4).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { spec ->
                            ServiceGridTile(
                                title = spec.title(lang),
                                icon = iconForService(spec.id),
                                iconBg = if (spec.id == "other_banks" || spec.id == "other_wallet") Color(0xFFFFF3E0) else CbePurpleSoft,
                                iconTint = if (spec.id == "other_banks" || spec.id == "other_wallet") Color(0xFFB35C00) else CbePurple,
                                onClick = {
                                    when (spec.id) {
                                        "other_banks" -> onOpenTransfer(TransferMode.OTHER_BANKS)
                                        "other_wallet" -> onOpenTransfer(TransferMode.OTHER_WALLETS)
                                        else -> onServiceMessage("${spec.title(lang).replace('\n', ' ')} — coming soon")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Recent Transactions section
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CbeCard,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = I18n.t(lang, "Recent Transactions", "የቅርብ ጊዜ እንቅስቃሴዎች"),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CbeInk,
                    )
                    Text(
                        text = I18n.t(lang, "See All", "ሁሉንም"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CbePurple,
                        modifier = Modifier.clickable(onClick = onOpenReceipts),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                if (state.transactions.isEmpty()) {
                    Text(
                        text = I18n.t(
                            lang,
                            "No transactions yet. Tap Send Money or To CBE Acct to begin.",
                            "እስካሁን ምንም እንቅስቃሴ የለም። ለመጀመር ገንዘብ ላክ ይንኩ።",
                        ),
                        fontSize = 13.sp,
                        color = CbeMuted,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                } else {
                    state.transactions.take(5).forEachIndexed { index, tx ->
                        TransactionRowItem(tx = tx, onClick = { onOpenReceipt(tx) })
                        if (index < state.transactions.take(5).lastIndex) {
                            HorizontalDivider(color = CbePurpleBorder.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
fun TransactionRowItem(
    tx: TransactionItem,
    onClick: () -> Unit,
) {
    val isCredit = tx.txType.equals("credit", ignoreCase = true)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isCredit) CbeGreenSoft else CbeRedSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isCredit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                contentDescription = null,
                tint = if (isCredit) CbeGreen else CbeRed,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tx.recipientName.ifBlank { tx.title },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = CbeInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${tx.transferLabel} • ${tx.dateFormatted}",
                fontSize = 11.sp,
                color = CbeMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${if (isCredit) "+" else "-"}${Formatters.formatMoney(tx.amount)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCredit) CbeGreen else CbeRed,
            )
            Text(
                text = "ETB",
                fontSize = 10.sp,
                color = CbeMuted,
            )
        }
    }
}

private fun iconForService(id: String): ImageVector = when (id) {
    "linked_bank" -> Icons.Rounded.AccountBalance
    "send_money" -> Icons.Rounded.Send
    "to_cbe" -> Icons.Rounded.SwapHoriz
    "air_time" -> Icons.Rounded.PhoneAndroid
    "cash_out" -> Icons.Rounded.AccountBalanceWallet
    "airtime_pkg" -> Icons.Rounded.Call
    "scheduled_pay" -> Icons.Rounded.Schedule
    "magic_pay" -> Icons.Rounded.AutoAwesome
    "other_banks" -> Icons.Rounded.AccountBalance
    "other_wallet" -> Icons.Rounded.AccountBalanceWallet
    "merchant" -> Icons.Rounded.Storefront
    "fuel_pay" -> Icons.Rounded.LocalGasStation
    "condominium" -> Icons.Rounded.Apartment
    "money_request" -> Icons.Rounded.RequestQuote
    "location" -> Icons.Rounded.LocationOn
    "play_win" -> Icons.Rounded.EmojiEvents
    else -> Icons.Rounded.AccountBalance
}
