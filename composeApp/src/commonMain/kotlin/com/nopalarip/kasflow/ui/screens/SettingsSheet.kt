package com.nopalarip.kasflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.model.AccentColorPreset
import com.nopalarip.kasflow.domain.model.ThemeMode
import com.nopalarip.kasflow.domain.model.ThemePreferences
import com.nopalarip.kasflow.ui.components.FinanceCard
import com.nopalarip.kasflow.ui.theme.FinancePalette
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    preferences: ThemePreferences,
    categoryCount: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentPresetChange: (AccentColorPreset) -> Unit,
    onOpenCategoryManager: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FinanceShapes.sheetTop,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = FinanceTheme.colors.scrim,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(FinanceSpacing.lg),
        ) {
            Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            FinanceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(FinanceShapes.lg)
                    .clickable(onClick = onOpenCategoryManager),
                shape = FinanceShapes.lg,
                contentPadding = PaddingValues(FinanceSpacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.sm),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Category,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column {
                            Text(
                                text = "Kelola Kategori",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$categoryCount kategori aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = FinanceTheme.colors.onSurfaceMuted,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = FinanceTheme.colors.onSurfaceMuted,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs)) {
                Text(
                    text = "Mode Tampilan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                val modes = listOf(
                    ThemeMode.SYSTEM to "System",
                    ThemeMode.LIGHT to "Light",
                    ThemeMode.DARK to "Dark",
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = preferences.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        ) {
                            Text(text = label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.sm)) {
                Text(
                    text = "Warna Aksen Tema",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AccentColorPreset.entries.forEach { preset ->
                        val swatchColor = parseHexColor(
                            if (isDark) preset.darkPrimaryHex else preset.lightPrimaryHex,
                        )
                        val isSelected = preferences.accentPreset == preset
                        val checkTint = if (isDark || preset == AccentColorPreset.AMBER) {
                            FinancePalette.DarkOnPrimaryText
                        } else {
                            FinancePalette.LightOnPrimaryText
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xxs),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(FinanceSpacing.minTouchTarget)
                                    .clip(CircleShape)
                                    .clickable { onAccentPresetChange(preset) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(
                                                    width = 2.dp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    shape = CircleShape,
                                                )
                                            } else {
                                                Modifier
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = preset.label,
                                            tint = checkTint,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = preset.label.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    FinanceTheme.colors.onSurfaceMuted
                                },
                            )
                        }
                    }
                }
            }

            FinanceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = FinanceShapes.lg,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentPadding = PaddingValues(FinanceSpacing.md),
            ) {
                Text(
                    text = "Backup & Restore JSON",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                Text(
                    text = "Simpan seluruh catatan ke file .json atau pulihkan dari backup lokal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Spacer(modifier = Modifier.height(FinanceSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.sm),
                ) {
                    OutlinedButton(
                        onClick = onExportJson,
                        shape = FinanceShapes.pill,
                        modifier = Modifier
                            .weight(1f)
                            .sizeIn(minHeight = FinanceSpacing.minTouchTarget),
                    ) {
                        Text(text = "Export JSON", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onImportJson,
                        shape = FinanceShapes.pill,
                        modifier = Modifier
                            .weight(1f)
                            .sizeIn(minHeight = FinanceSpacing.minTouchTarget),
                    ) {
                        Text(text = "Import JSON", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(FinanceSpacing.xs))
        }
    }
}
