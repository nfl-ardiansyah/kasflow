package com.nopalarip.kasflow.domain.util

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals

class DateUtilsTest {

    @Test
    fun monthNames_haveTwelveIndonesianEntries() {
        assertEquals(12, DateUtils.MONTH_NAMES_ID.size)
        assertEquals(12, DateUtils.MONTH_NAMES_LONG_ID.size)
        assertEquals("Agu", DateUtils.MONTH_NAMES_ID[7])
        assertEquals("Des", DateUtils.MONTH_NAMES_ID[11])
        assertEquals("Agustus", DateUtils.MONTH_NAMES_LONG_ID[7])
    }

    @Test
    fun formatShortDateId_and_toMonthKey_matchExpectedFormat() {
        val tz = TimeZone.UTC
        val epochMs = LocalDateTime(2026, 3, 1, 10, 30).toInstant(tz).toEpochMilliseconds()
        assertEquals("1 Mar 2026", DateUtils.formatShortDateId(epochMs, tz))
        assertEquals("2026-03", DateUtils.epochMsToMonthKey(epochMs, tz))
        assertEquals("Maret 2026", DateUtils.formatMonthLabelId("2026-03"))
        assertEquals("Mar 2026", DateUtils.formatShortMonthLabelId("2026-03"))
    }

    @Test
    fun epochMsToMonthKey_appliesCutoffDay24() {
        val tz = TimeZone.UTC
        val day24 = LocalDateTime(2026, 11, 24, 23, 59).toInstant(tz).toEpochMilliseconds()
        val day25 = LocalDateTime(2026, 11, 25, 0, 0).toInstant(tz).toEpochMilliseconds()
        val dec24 = LocalDateTime(2026, 12, 24, 18, 0).toInstant(tz).toEpochMilliseconds()
        val dec25 = LocalDateTime(2026, 12, 25, 8, 0).toInstant(tz).toEpochMilliseconds()

        assertEquals("2026-11", DateUtils.epochMsToMonthKey(day24, tz))
        assertEquals("2026-12", DateUtils.epochMsToMonthKey(day25, tz))
        assertEquals("2026-12", DateUtils.epochMsToMonthKey(dec24, tz))
        assertEquals("2027-01", DateUtils.epochMsToMonthKey(dec25, tz))
    }

    @Test
    fun resolveMonthKeyForEntry_alwaysFollowsActiveMonthWhenProvided() {
        val tz = TimeZone.UTC
        val dec24 = LocalDateTime(2026, 12, 24, 10, 0).toInstant(tz).toEpochMilliseconds()
        val jan1 = LocalDateTime(2027, 1, 1, 10, 0).toInstant(tz).toEpochMilliseconds()
        val nov25 = LocalDateTime(2026, 11, 25, 10, 0).toInstant(tz).toEpochMilliseconds()

        // Backdate 24 Des saat membuka Jan 2027 -> tetap masuk Jan 2027
        assertEquals(
            "2027-01",
            DateUtils.resolveMonthKeyForEntry(
                dateEpochMs = dec24,
                activeMonthKey = "2027-01",
                timeZone = tz,
            ),
        )
        // Forward-date 1 Jan saat membuka Des 2026 -> tetap masuk Des 2026
        assertEquals(
            "2026-12",
            DateUtils.resolveMonthKeyForEntry(
                dateEpochMs = jan1,
                activeMonthKey = "2026-12",
                timeZone = tz,
            ),
        )
        // Tanpa activeMonthKey -> fallback cutoff 24 (25 Nov -> Des 2026)
        assertEquals(
            "2026-12",
            DateUtils.resolveMonthKeyForEntry(
                dateEpochMs = nov25,
                activeMonthKey = null,
                timeZone = tz,
            ),
        )
    }

    @Test
    fun shiftMonthKey_handlesYearBoundaries() {
        assertEquals("2025-12", DateUtils.shiftMonthKey("2026-01", -1))
        assertEquals("2026-01", DateUtils.shiftMonthKey("2025-12", 1))
        assertEquals("2027-02", DateUtils.shiftMonthKey("2026-12", 2))
    }

    @Test
    fun formatBackupFileName_formatsIsoDate() {
        val tz = TimeZone.UTC
        val epochMs = LocalDateTime(2026, 12, 5, 7, 15).toInstant(tz).toEpochMilliseconds()
        assertEquals(
            "finance-dashboard-backup-2026-12-05.json",
            DateUtils.formatBackupFileName(epochMs, tz),
        )
    }
}
