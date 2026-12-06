package com.nopalarip.kasflow.domain.util

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Shared date utilities untuk konversi tanggal UI Indonesia dan monthKey ("YYYY-MM").
 * Parity dengan `remaster/src/utils/dates.js`.
 */
object DateUtils {
    const val BOOKKEEPING_CUTOFF_DAY: Int = 24

    val MONTH_NAMES_ID: List<String> = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
    )

    val MONTH_NAMES_LONG_ID: List<String> = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember",
    )

    fun currentEpochMs(): Long = Clock.System.now().toEpochMilliseconds()

    fun currentMonthKey(timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
        return epochMsToMonthKey(currentEpochMs(), timeZone)
    }

    fun toMonthKey(year: Int, monthNumber: Int): String {
        require(monthNumber in 1..12) { "Bulan harus antara 1..12." }
        val monthStr = monthNumber.toString().padStart(2, '0')
        return "$year-$monthStr"
    }

    /**
     * Memetakan tanggal transaksi ke monthKey pembukuan ("YYYY-MM") dengan cutoff tanggal 24.
     * Transaksi tanggal 1..24 masuk ke bulan berjalan; tanggal 25..31 masuk ke bulan berikutnya.
     */
    fun epochMsToMonthKey(
        epochMs: Long,
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): String {
        val local = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(timeZone)
        val baseMonthKey = toMonthKey(local.year, local.monthNumber)
        return if (local.dayOfMonth > BOOKKEEPING_CUTOFF_DAY) {
            shiftMonthKey(baseMonthKey, 1)
        } else {
            baseMonthKey
        }
    }

    /**
     * Menentukan monthKey untuk transaksi baru/edit:
     * - Jika pengguna sedang berada di bulan berjalan (`activeMonthKey == currentMonthKey`),
     *   gunakan tanggal transaksi + cutoff 24 (`epochMsToMonthKey`).
     * - Jika pengguna sengaja membuka bulan lain di Month Picker (mis. membuka Des saat bulan Agu),
     *   pertahankan `activeMonthKey` agar transaksi tidak tertarik ke bulan tanggal form.
     */
    fun resolveMonthKeyForEntry(
        dateEpochMs: Long,
        activeMonthKey: String? = null,
        currentMonthKey: String = currentMonthKey(),
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): String {
        return if (activeMonthKey != null && activeMonthKey != currentMonthKey) {
            Validators.validateMonthKey(activeMonthKey)
            activeMonthKey
        } else {
            epochMsToMonthKey(dateEpochMs, timeZone)
        }
    }

    /**
     * Format epoch ms ke string pendek Indonesia tanpa zero-padding tanggal, e.g. "1 Mar 2026".
     */
    fun formatShortDateId(
        epochMs: Long,
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): String {
        val local = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(timeZone)
        val monthName = MONTH_NAMES_ID[local.monthNumber - 1]
        return "${local.dayOfMonth} $monthName ${local.year}"
    }

    /**
     * Format "YYYY-MM" ke label bulan panjang Indonesia, e.g. "Maret 2026".
     */
    fun formatMonthLabelId(monthKey: String): String {
        val (year, month) = parseMonthKey(monthKey)
        return "${MONTH_NAMES_LONG_ID[month - 1]} $year"
    }

    /**
     * Format "YYYY-MM" ke label bulan 3 huruf Indonesia, e.g. "Mar 2026".
     */
    fun formatShortMonthLabelId(monthKey: String): String {
        val (year, month) = parseMonthKey(monthKey)
        return "${MONTH_NAMES_ID[month - 1]} $year"
    }

    fun formatBackupFileName(
        epochMs: Long = currentEpochMs(),
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): String {
        val local = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(timeZone)
        val month = local.monthNumber.toString().padStart(2, '0')
        val day = local.dayOfMonth.toString().padStart(2, '0')
        return "finance-dashboard-backup-${local.year}-$month-$day.json"
    }

    /**
     * Menggeser monthKey sebesar `deltaMonths` (positif atau negatif).
     */
    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        val (year, month) = parseMonthKey(monthKey)
        val totalMonths = year * 12 + (month - 1) + deltaMonths
        val newYear = totalMonths.floorDiv(12)
        val newMonth = totalMonths.mod(12) + 1
        return toMonthKey(newYear, newMonth)
    }

    private fun parseMonthKey(monthKey: String): Pair<Int, Int> {
        Validators.validateMonthKey(monthKey)
        val parts = monthKey.split("-")
        return parts[0].toInt() to parts[1].toInt()
    }
}
