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
