package com.nopalarip.kasflow.domain.util

import kotlin.math.abs

/**
 * Formatter Rupiah `id-ID` tanpa desimal dan helper live dot masking (`50.000`).
 * Parity dengan `remaster/src/utils/formatter.js` dan `mobile/DESIGN.md`.
 */
object RupiahFormatter {

    fun formatRupiah(amount: Long): String {
        val sign = if (amount < 0L) "-" else ""
        val absValue = if (amount == Long.MIN_VALUE) Long.MAX_VALUE else abs(amount)
        val grouped = formatDigitsWithDots(absValue.toString())
        return "${sign}Rp $grouped"
    }

    fun formatNumberWithDots(rawInput: String): String {
        val digitsOnly = rawInput.filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return ""
        val normalized = digitsOnly.trimStart('0').ifEmpty { "0" }
        return formatDigitsWithDots(normalized)
    }

    fun parseFormattedAmount(input: String): Long? {
        val digitsOnly = input.filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return null
        return digitsOnly.toLongOrNull()
    }

    private fun formatDigitsWithDots(digits: String): String {
        if (digits.length <= 3) return digits
        val sb = StringBuilder(digits.length + digits.length / 3)
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                sb.append('.')
            }
            sb.append(digits[i])
            count++
        }
        return sb.reverse().toString()
    }
}
