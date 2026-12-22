package com.cbe.cbebirrtransfer.kotlin.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.random.Random

object Formatters {
    private val ethTz = TimeZone.getTimeZone("Africa/Addis_Ababa")

    fun formatMoney(amount: Double): String {
        val df = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
        return df.format(amount)
    }

    fun formatReceiptDate(ms: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US)
        fmt.timeZone = ethTz
        return fmt.format(Date(ms))
    }

    fun formatShortTime(ms: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("h:mm a", Locale.US)
        fmt.timeZone = ethTz
        return fmt.format(Date(ms))
    }

    fun formatTxDate(ms: Long): String {
        val fmt = SimpleDateFormat("MMM dd, yyyy • h:mm a", Locale.US)
        fmt.timeZone = ethTz
        return fmt.format(Date(ms))
    }

    fun calculateServiceCharge(amount: Double, isOtherBank: Boolean): Pair<Double, Double> {
        if (amount <= 0.0) return 0.0 to 0.0
        val baseFee = when {
            isOtherBank && amount <= 1000.0 -> 5.0
            isOtherBank && amount <= 5000.0 -> 10.0
            isOtherBank -> 15.0
            amount <= 500.0 -> 0.0
            amount <= 2000.0 -> 2.0
            else -> 5.0
        }
        val vat = ((baseFee * 0.15) * 100.0).roundToLong() / 100.0
        return baseFee to vat
    }

    fun generateTxnRef(prefix: String = "FT"): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val body = buildString {
            repeat(10) { append(chars[Random.nextInt(chars.length)]) }
        }
        return "$prefix$body"
    }

    fun generateOrderId(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789"
        return buildString {
            append("DL")
            repeat(8) { append(chars[Random.nextInt(chars.length)]) }
        }
    }

    fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 9 && (digits.startsWith("9") || digits.startsWith("7")) -> "0$digits"
            digits.length == 12 && digits.startsWith("251") -> "0${digits.substring(3)}"
            else -> digits
        }
    }

    fun maskAccount(account: String): String {
        val clean = account.trim()
        if (clean.length <= 4) return clean
        return "${clean.take(2)}${"*".repeat((clean.length - 4).coerceAtMost(8))}${clean.takeLast(2)}"
    }

    fun amountToWords(amount: Double): String {
        val safe = abs(amount)
        val whole = floor(safe).toLong()
        val cents = ((safe - whole) * 100.0).roundToLong().toInt()
        val wholeWords = numberToWords(whole)
        return if (cents > 0) {
            "ETB $wholeWords and ${numberToWords(cents.toLong())} Cents Only"
        } else {
            "ETB $wholeWords Birr Only"
        }
    }

    private val ones = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen",
    )
    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety",
    )

    private fun numberToWords(n: Long): String {
        if (n == 0L) return "Zero"
        return convertChunk(n).trim().replace(Regex("\\s+"), " ")
    }

    private fun convertChunk(n: Long): String = when {
        n < 20 -> ones[n.toInt()]
        n < 100 -> "${tens[(n / 10).toInt()]} ${ones[(n % 10).toInt()]}"
        n < 1_000 -> "${ones[(n / 100).toInt()]} Hundred ${convertChunk(n % 100)}"
        n < 1_000_000 -> "${convertChunk(n / 1_000)} Thousand ${convertChunk(n % 1_000)}"
        n < 1_000_000_000 -> "${convertChunk(n / 1_000_000)} Million ${convertChunk(n % 1_000_000)}"
        else -> "${convertChunk(n / 1_000_000_000)} Billion ${convertChunk(n % 1_000_000_000)}"
    }
}
