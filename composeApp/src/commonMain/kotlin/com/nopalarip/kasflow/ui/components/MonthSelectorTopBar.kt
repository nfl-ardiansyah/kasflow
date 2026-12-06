package com.nopalarip.kasflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun MonthSelectorTopBar(
    monthLabel: String,
    showMonthSelector: Boolean,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (showMonthSelector) {
                Surface(
                    modifier = Modifier.width(204.dp),
                    shape = FinanceShapes.pill,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = BorderStroke(
                        FinanceSpacing.cardBorderWidth,
                        MaterialTheme.colorScheme.outline,
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = FinanceSpacing.xxs),
                    ) {
                        IconButton(
                            onClick = onPrevMonth,
                            modifier = Modifier.sizeIn(
                                minWidth = FinanceSpacing.minTouchTarget,
                                minHeight = FinanceSpacing.minTouchTarget,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Bulan sebelumnya",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )

                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.sizeIn(
                                minWidth = FinanceSpacing.minTouchTarget,
                                minHeight = FinanceSpacing.minTouchTarget,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Bulan berikutnya",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Laporan Tahunan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = FinanceSpacing.xs),
                )
            }

            Surface(
                shape = FinanceShapes.pill,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = BorderStroke(
                    FinanceSpacing.cardBorderWidth,
                    MaterialTheme.colorScheme.outline,
                ),
            ) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.sizeIn(
                        minWidth = FinanceSpacing.minTouchTarget,
                        minHeight = FinanceSpacing.minTouchTarget,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Pengaturan",
                        tint = FinanceTheme.colors.onSurfaceMuted,
                    )
                }
            }
        }
    }
}
