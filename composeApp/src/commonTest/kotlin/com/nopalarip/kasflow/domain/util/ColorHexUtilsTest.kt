package com.nopalarip.kasflow.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ColorHexUtilsTest {

    @Test
    fun normalizeHexOrNull_validatesAndUppercases() {
        assertEquals("#FF647C", ColorHexUtils.normalizeHexOrNull("#ff647c"))
        assertEquals("#2563EB", ColorHexUtils.normalizeHexOrNull(" 2563eb "))
        assertNull(ColorHexUtils.normalizeHexOrNull("#12345"))
        assertNull(ColorHexUtils.normalizeHexOrNull("#GGGGGG"))
        assertNull(ColorHexUtils.normalizeHexOrNull(""))
    }

    @Test
    fun hsvToHex_and_hexToHsv_roundTripPrimaryColors() {
        assertEquals("#FF0000", ColorHexUtils.hsvToHex(0f, 1f, 1f))
        assertEquals("#00FF00", ColorHexUtils.hsvToHex(120f, 1f, 1f))
        assertEquals("#0000FF", ColorHexUtils.hsvToHex(240f, 1f, 1f))

        val (h, s, v) = ColorHexUtils.hexToHsv("#2563EB")
        val reconstructed = ColorHexUtils.hsvToHex(h, s, v)
        assertEquals("#2563EB", reconstructed)
    }
}
