package com.cbe.cbebirrtransfer.kotlin.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cbe.cbebirrtransfer.kotlin.data.AppLanguage
import com.cbe.cbebirrtransfer.kotlin.data.I18n
import com.cbe.cbebirrtransfer.kotlin.data.ReceiptData
import com.cbe.cbebirrtransfer.kotlin.data.TransactionItem
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeBrandLogo
import com.cbe.cbebirrtransfer.kotlin.ui.components.CbeHeaderBar
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeCard
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGreen
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeGreenSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeInk
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeMuted
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurple
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleBorder
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleDark
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbePurpleSoft
import com.cbe.cbebirrtransfer.kotlin.ui.theme.CbeSurface
import com.cbe.cbebirrtransfer.kotlin.util.Formatters
import com.cbe.cbebirrtransfer.kotlin.util.QrCodeGenerator
import com.cbe.cbebirrtransfer.kotlin.util.ReceiptPdfExporter

@Composable
fun ReceiptListScreen(
    transactions: List<TransactionItem>,
    language: AppLanguage,
    onBack: () -> Unit,
    onSelectTransaction: (TransactionItem) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        CbeHeaderBar(
            title = I18n.t(language, "Transactions & Receipts", "እንቅስቃሴዎች እና ደረሰኞች"),
            subtitle = "${transactions.size} ${I18n.t(language, "records", "መዝገቦች")}",
            onBack = onBack,
        )

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(CbePurpleSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = CbePurple, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = I18n.t(language, "No receipts yet", "ምንም ደረሰኝ የለም"),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CbeInk,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = I18n.t(language, "Completed transfers will appear here.", "የተጠናቀቁ ዝውውሮች እዚህ ይታያሉ።"),
                        fontSize = 13.sp,
                        color = CbeMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(transactions, key = { _, tx -> tx.id }) { _, tx ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CbeCard,
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                            TransactionRowItem(tx = tx, onClick = { onSelectTransaction(tx) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptDetailScreen(
    receipt: ReceiptData?,
    language: AppLanguage,
    onBack: () -> Unit,
    onDoneHome: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CbeSurface),
    ) {
        CbeHeaderBar(
            title = I18n.t(language, "Official Payment Receipt", "ኦፊሴላዊ የክፍያ ደረሰኝ"),
            subtitle = receipt?.ref,
            onBack = onBack,
        )

        if (receipt == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(I18n.t(language, "Receipt not found", "ደረሰኝ አልተገኘም"), color = CbeMuted)
            }
            return
        }

        val qrBitmap = remember(receipt.qrUrl) {
            QrCodeGenerator.generate(receipt.qrUrl.ifBlank { receipt.ref }, 340)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CbeCard,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Header brand row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CbeBrandLogo(size = 46.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Commercial Bank of Ethiopia",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CbePurpleDark,
                            )
                            Text(
                                text = "CBEBirr Plus • Official Receipt",
                                fontSize = 11.sp,
                                color = CbeMuted,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CbeGreenSoft,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CbeGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = receipt.status,
                                    color = CbeGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Total highlight box
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CbePurpleSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = I18n.t(language, "TOTAL PAID AMOUNT", "ጠቅላላ የተከፈለ መጠን"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CbeMuted,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ETB ${Formatters.formatMoney(receipt.totalPaid)}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = CbePurpleDark,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = Formatters.amountToWords(receipt.totalPaid),
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic,
                                color = CbeMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ReceiptRow(I18n.t(language, "Reference No.", "የማጣቀሻ ቁጥር"), receipt.ref)
                    ReceiptRow(I18n.t(language, "Order ID", "ትዕዛዝ ቁጥር"), receipt.orderId)
                    ReceiptRow(I18n.t(language, "Date & Time", "ቀን እና ሰዓት"), receipt.dateDisplay)
                    ReceiptRow(I18n.t(language, "Payer", "ከፋይ"), receipt.senderName.ifBlank { "CBEBirr Customer" })
                    ReceiptRow(I18n.t(language, "Payer Account", "የከፋይ ሂሳብ"), receipt.senderAccount.ifBlank { "-" })
                    ReceiptRow(I18n.t(language, "Receiver", "ተቀባይ"), receipt.receiverName.ifBlank { "-" })
                    ReceiptRow(I18n.t(language, "Receiver Account", "የተቀባይ ሂሳብ"), receipt.receiverAccount.ifBlank { "-" })
                    ReceiptRow(I18n.t(language, "Destination", "ባንክ / ዋሌት"), receipt.bankName)
                    ReceiptRow(I18n.t(language, "Transfer Amount", "መጠን"), "ETB ${Formatters.formatMoney(receipt.amount)}")
                    ReceiptRow(I18n.t(language, "Service Charge", "የአገልግሎት ክፍያ"), "ETB ${Formatters.formatMoney(receipt.serviceCharge)}")
                    ReceiptRow(I18n.t(language, "VAT (15%)", "ቫት (15%)"), "ETB ${Formatters.formatMoney(receipt.vat)}")
                    ReceiptRow(I18n.t(language, "Reason", "ምክንያት"), receipt.reason.ifBlank { "Transfer" }, showDivider = false)

                    if (qrBitmap != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = CbePurpleBorder)
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Receipt QR",
                                modifier = Modifier.size(148.dp),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = I18n.t(language, "Scan QR to verify receipt", "ደረሰኙን ለማረጋገጥ QR ይቃኙ"),
                                fontSize = 11.sp,
                                color = CbeMuted,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { ReceiptPdfExporter.shareReceiptPdf(context, receipt) },
                colors = ButtonDefaults.buttonColors(containerColor = CbePurple),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = I18n.t(language, "Save & Share PDF Receipt", "PDF ደረሰኝ አስቀምጥ እና አጋራ"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
            }

            OutlinedButton(
                onClick = onDoneHome,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CbePurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(
                    text = I18n.t(language, "Back to Home", "ወደ ዋና ገጽ ተመለስ"),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, showDivider: Boolean = true) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = CbeMuted,
                modifier = Modifier.weight(0.45f),
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = CbeInk,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.55f),
            )
        }
        if (showDivider) {
            HorizontalDivider(color = Color(0xFFF0E8F4))
        }
    }
}
