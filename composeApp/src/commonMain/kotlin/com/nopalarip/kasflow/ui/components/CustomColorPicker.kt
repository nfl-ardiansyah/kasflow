package com.nopalarip.kasflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.util.ColorHexUtils
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor

private val HUE_SPECTRUM = listOf(
    Color(0xFFFF0000),
    Color(0xFFFFFF00),
    Color(0xFF00FF00),
    Color(0xFF00FFFF),
    Color(0xFF0000FF),
    Color(0xFFFF00FF),
    Color(0xFFFF0000),
)

@Composable
fun CustomColorPicker(
    selectedHex: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialHsv = remember(selectedHex) { ColorHexUtils.hexToHsv(selectedHex) }
    var hue by remember { mutableFloatStateOf(initialHsv.first) }
    var saturation by remember { mutableFloatStateOf(initialHsv.second) }
    var brightness by remember { mutableFloatStateOf(initialHsv.third) }
    var hexInput by remember { mutableStateOf(ColorHexUtils.normalizeHexOrNull(selectedHex) ?: "#2563EB") }
    var hexError by remember { mutableStateOf<String?>(null) }

    // Sync dari luar jika user memilih swatch preset saat picker terbuka
    LaunchedEffect(selectedHex) {
        val normalized = ColorHexUtils.normalizeHexOrNull(selectedHex)
        if (normalized != null && !normalized.equals(hexInput, ignoreCase = true)) {
            val (h, s, v) = ColorHexUtils.hexToHsv(normalized)
            hue = h
            saturation = s
            brightness = v
            hexInput = normalized
            hexError = null
        }
    }

    fun emitFromHsv() {
        val nextHex = ColorHexUtils.hsvToHex(hue, saturation, brightness)
        hexInput = nextHex
        hexError = null
        onColorSelected(nextHex)
    }

    val previewColor = parseHexColor(ColorHexUtils.hsvToHex(hue, saturation, brightness))
    val pureHueColor = parseHexColor(ColorHexUtils.hsvToHex(hue, 1f, 1f))

    FinanceCard(
        modifier = modifier.fillMaxWidth(),
        shape = FinanceShapes.md,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentPadding = PaddingValues(FinanceSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.sm),
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = previewColor,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                ) {}

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.uppercase().take(7)
                        hexInput = cleaned
                        val normalized = ColorHexUtils.normalizeHexOrNull(cleaned)
                        if (normalized != null) {
                            val (h, s, v) = ColorHexUtils.hexToHsv(normalized)
                            hue = h
                            saturation = s
                            brightness = v
                            hexError = null
                            onColorSelected(normalized)
                        } else {
                            hexError = "Format #RRGGBB"
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Kode Hex", style = MaterialTheme.typography.bodySmall) },
                    isError = hexError != null,
                    supportingText = hexError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = FinanceShapes.md,
                    textStyle = FinanceTheme.numbers.amountRow.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
            }

            Column {
                Text(
                    text = "Hue",
                    style = MaterialTheme.typography.labelMedium,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(FinanceShapes.pill)
                        .background(Brush.horizontalGradient(HUE_SPECTRUM))
                        .border(1.dp, MaterialTheme.colorScheme.outline, FinanceShapes.pill),
                )
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        emitFromHsv()
                    },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = pureHueColor,
                        activeTrackColor = pureHueColor,
                    ),
                )
            }

            Column {
                Text(
                    text = "Saturasi",
                    style = MaterialTheme.typography.labelMedium,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Slider(
                    value = saturation,
                    onValueChange = {
                        saturation = it
                        emitFromHsv()
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = previewColor,
                        activeTrackColor = pureHueColor,
                    ),
                )
            }

            Column {
                Text(
                    text = "Kecerahan",
                    style = MaterialTheme.typography.labelMedium,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Slider(
                    value = brightness,
                    onValueChange = {
                        brightness = it
                        emitFromHsv()
                    },
                    valueRange = 0.15f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = previewColor,
                        activeTrackColor = previewColor,
                    ),
                )
            }
        }
    }
}
