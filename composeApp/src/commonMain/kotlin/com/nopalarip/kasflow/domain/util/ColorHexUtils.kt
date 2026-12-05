package com.nopalarip.kasflow.domain.util

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Pure KMP utility untuk validasi dan konversi warna Hex `#RRGGBB` ↔ HSV.
 */
object ColorHexUtils {
    private val HEX_6_REGEX = Regex("^[0-9A-Fa-f]{6}$")

    fun normalizeHexOrNull(input: String): String? {
        val clean = input.trim().removePrefix("#")
        if (!HEX_6_REGEX.matches(clean)) return null
        return "#${clean.uppercase()}"
    }

    fun hsvToHex(hue: Float, saturation: Float, value: Float): String {
        val h = ((hue % 360f) + 360f) % 360f
        val s = saturation.coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)

        val c = v * s
        val x = c * (1f - abs(((h / 60f) % 2f) - 1f))
        val m = v - c

        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }

        val r = ((r1 + m) * 255f).roundToInt().coerceIn(0, 255)
        val g = ((g1 + m) * 255f).roundToInt().coerceIn(0, 255)
        val b = ((b1 + m) * 255f).roundToInt().coerceIn(0, 255)

        return "#" + r.toHexByte() + g.toHexByte() + b.toHexByte()
    }

    fun hexToHsv(hex: String): Triple<Float, Float, Float> {
        val normalized = normalizeHexOrNull(hex) ?: return Triple(0f, 0f, 0.58f)
        val clean = normalized.removePrefix("#")
        val r = clean.substring(0, 2).toInt(16) / 255f
        val g = clean.substring(2, 4).toInt(16) / 255f
        val b = clean.substring(4, 6).toInt(16) / 255f

        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val delta = max - min

        val hue = when {
            delta == 0f -> 0f
            max == r -> 60f * (((g - b) / delta) % 6f)
            max == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        val saturation = if (max == 0f) 0f else delta / max
        return Triple(hue, saturation, max)
    }

    private fun Int.toHexByte(): String = toString(16).uppercase().padStart(2, '0')
}
