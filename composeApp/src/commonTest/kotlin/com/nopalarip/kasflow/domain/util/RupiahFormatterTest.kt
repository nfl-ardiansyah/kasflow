package com.nopalarip.kasflow.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RupiahFormatterTest {

    @Test
    fun formatRupiah_formatsIndonesianCurrencyWithoutDecimals() {
        assertEquals("Rp 0", RupiahFormatter.formatRupiah(0L))
        assertEquals("Rp 500", RupiahFormatter.formatRupiah(500L))
        assertEquals("Rp 50.000", RupiahFormatter.formatRupiah(50_000L))
        assertEquals("Rp 1.250.000", RupiahFormatter.formatRupiah(1_250_000L))
        assertEquals("-Rp 75.000", RupiahFormatter.formatRupiah(-75_000L))
    }

    @Test
    fun formatNumberWithDots_stripsNonDigitsAndAddsThousandSeparators() {
        assertEquals("", RupiahFormatter.formatNumberWithDots(""))
        assertEquals("", RupiahFormatter.formatNumberWithDots("abc"))
        assertEquals("50.000", RupiahFormatter.formatNumberWithDots("50000"))
        assertEquals("1.250.000", RupiahFormatter.formatNumberWithDots("Rp 1.250.000"))
        assertEquals("5.000", RupiahFormatter.formatNumberWithDots("005000"))
    }

    @Test
    fun parseFormattedAmount_parsesCleanly() {
        assertNull(RupiahFormatter.parseFormattedAmount(""))
        assertNull(RupiahFormatter.parseFormattedAmount("Rp "))
        assertEquals(50_000L, RupiahFormatter.parseFormattedAmount("50.000"))
        assertEquals(1_250_000L, RupiahFormatter.parseFormattedAmount("Rp 1.250.000"))
    }
}
