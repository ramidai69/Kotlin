package com.cbe.cbebirrtransfer.kotlin.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.cbe.cbebirrtransfer.kotlin.data.ReceiptData
import java.io.File
import java.io.FileOutputStream

object ReceiptPdfExporter {
    fun createPdfFile(context: Context, receipt: ReceiptData): File? {
        return try {
            val doc = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val purple = Color.parseColor("#FF7A1C7D")
            val lightPurple = Color.parseColor("#FFF6ECFA")
            val darkText = Color.parseColor("#FF1F1724")
            val mutedText = Color.parseColor("#FF645B6B")
            val borderCol = Color.parseColor("#FFE2D7E8")

            val bgPaint = Paint().apply { color = Color.WHITE }
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

            // Header band
            val headerPaint = Paint().apply { color = purple }
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 118f, headerPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 22f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFF3D8F5")
                textSize = 12f
            }
            canvas.drawText("Commercial Bank of Ethiopia", 36f, 48f, titlePaint)
            canvas.drawText("CBEBirr Plus • Official Payment Receipt", 36f, 72f, subPaint)
            canvas.drawText("Ref: ${receipt.ref}", 36f, 96f, subPaint)

            // Card container
            val cardRect = RectF(36f, 140f, pageWidth - 36f, 675f)
            val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderCol
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            canvas.drawRoundRect(cardRect, 12f, 12f, cardBorder)

            // Summary strip
            val summaryRect = RectF(52f, 158f, pageWidth - 52f, 224f)
            val summaryBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = lightPurple }
            canvas.drawRoundRect(summaryRect, 8f, 8f, summaryBg)

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedText
                textSize = 11.5f
            }
            val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkText
                textSize = 12.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val amtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = purple
                textSize = 24f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            canvas.drawText("TOTAL PAID AMOUNT", 68f, 180f, labelPaint)
            canvas.drawText("ETB ${Formatters.formatMoney(receipt.totalPaid)}", 68f, 209f, amtPaint)
            canvas.drawText("STATUS: ${receipt.status.uppercase()}", pageWidth - 190f, 200f, valuePaint)

            val rows = listOf(
                "Transaction Reference" to receipt.ref,
                "Order / Transaction ID" to receipt.orderId,
                "Date & Time (EAT)" to receipt.dateDisplay,
                "Payer Name" to receipt.senderName.ifBlank { "CBEBirr Customer" },
                "Payer Account / Phone" to receipt.senderAccount.ifBlank { "-" },
                "Receiver Name" to receipt.receiverName.ifBlank { "-" },
                "Receiver Account / Phone" to receipt.receiverAccount.ifBlank { "-" },
                "Destination Bank / Wallet" to receipt.bankName.ifBlank { "CBEBirr" },
                "Transfer Amount" to "ETB ${Formatters.formatMoney(receipt.amount)}",
                "Service Charge" to "ETB ${Formatters.formatMoney(receipt.serviceCharge)}",
                "VAT (15%)" to "ETB ${Formatters.formatMoney(receipt.vat)}",
                "Reason" to receipt.reason.ifBlank { "Transfer" },
            )

            val linePaint = Paint().apply {
                color = Color.parseColor("#FFEEE7F2")
                strokeWidth = 1f
            }
            var y = 260f
            for ((label, value) in rows) {
                canvas.drawText(label, 58f, y, labelPaint)
                canvas.drawText(value.take(40), 250f, y, valuePaint)
                canvas.drawLine(56f, y + 10f, pageWidth - 56f, y + 10f, linePaint)
                y += 32f
            }

            // Amount in words
            canvas.drawText("Amount in Words:", 58f, y + 10f, labelPaint)
            val wordsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkText
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            }
            canvas.drawText(Formatters.amountToWords(receipt.totalPaid).take(75), 58f, y + 28f, wordsPaint)

            // QR Code
            if (receipt.qrUrl.isNotBlank()) {
                val qrBmp = QrCodeGenerator.generate(receipt.qrUrl, 130)
                if (qrBmp != null) {
                    canvas.drawBitmap(qrBmp, pageWidth - 178f, 690f, null)
                    canvas.drawText("Scan to verify", pageWidth - 150f, 830f, labelPaint)
                }
            }

            canvas.drawText("Generated by CBEBirr Plus Native Android App", 36f, 750f, labelPaint)
            canvas.drawText("Thank you for banking with Commercial Bank of Ethiopia.", 36f, 770f, labelPaint)

            doc.finishPage(page)

            val cacheDir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val safeRef = receipt.ref.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "receipt" }
            val outFile = File(cacheDir, "CBEBirr_Receipt_$safeRef.pdf")
            FileOutputStream(outFile).use { fos -> doc.writeTo(fos) }
            doc.close()

            // Best-effort copy into Downloads folder as well
            try {
                val dlDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                if (dlDir != null) {
                    outFile.copyTo(File(dlDir, outFile.name), overwrite = true)
                }
            } catch (_: Throwable) {
            }

            outFile
        } catch (_: Throwable) {
            null
        }
    }

    fun shareReceiptPdf(context: Context, receipt: ReceiptData) {
        val pdfFile = createPdfFile(context, receipt)
        if (pdfFile == null) {
            Toast.makeText(context, "Could not generate PDF receipt", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile,
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "CBEBirr Receipt ${receipt.ref}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Receipt PDF"))
        } catch (_: Throwable) {
            Toast.makeText(context, "Saved PDF: ${pdfFile.name}", Toast.LENGTH_LONG).show()
        }
    }
}
