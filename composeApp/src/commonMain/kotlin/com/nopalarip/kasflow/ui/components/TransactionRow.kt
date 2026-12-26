package com.nopalarip.kasflow.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.model.ExpenseStatus
import com.nopalarip.kasflow.domain.model.IncomeStatus
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun TransactionRow(
    title: String,
    subtitle: String,
    dateText: String,
    amount: Long,
    isIncome: Boolean,
    icon: ImageVector,
    tintColor: Color,
    status: ExpenseStatus? = null,
    incomeStatus: IncomeStatus? = null,
    onToggleStatus: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(FinanceShapes.md)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                },
            ),
        shape = FinanceShapes.md,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(FinanceSpacing.cardBorderWidth, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(FinanceShapes.sm)
                    .background(tintColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(FinanceSpacing.sm))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.xxs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = FinanceTheme.colors.onSurfaceMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (dateText.isNotBlank()) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelMedium,
                                color = FinanceTheme.colors.onSurfaceMuted,
                                maxLines = 1,
                            )
                        }
                    }
                    if (dateText.isNotBlank()) {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = FinanceTheme.colors.onSurfaceMuted,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(FinanceSpacing.xs))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xxs),
            ) {
                val formattedAmount = if (isIncome) {
                    "+${RupiahFormatter.formatRupiah(amount)}"
                } else {
                    "-${RupiahFormatter.formatRupiah(amount)}"
                }
                Text(
                    text = formattedAmount,
                    style = FinanceTheme.numbers.amountRow,
                    color = if (isIncome) FinanceTheme.colors.income else FinanceTheme.colors.expense,
                    maxLines = 1,
                )

                val statusPair: Pair<Boolean, String>? = when {
                    !isIncome && status != null -> {
                        val done = status == ExpenseStatus.DONE
                        done to if (done) "Lunas" else "Belum Lunas"
                    }
                    isIncome && incomeStatus != null -> {
                        val done = incomeStatus == IncomeStatus.DONE
                        done to if (done) "Cair" else "Belum Cair"
                    }
                    else -> null
                }

                if (statusPair != null && onToggleStatus != null) {
                    val (isDone, statusLabel) = statusPair
                    val pillBg by animateColorAsState(
                        targetValue = if (isDone) {
                            FinanceTheme.colors.incomeContainer
                        } else {
                            FinanceTheme.colors.expenseContainer
                        },
                        animationSpec = tween(durationMillis = 200),
                    )
                    val pillTextColor by animateColorAsState(
                        targetValue = if (isDone) {
                            FinanceTheme.colors.income
                        } else {
                            FinanceTheme.colors.expense
                        },
                        animationSpec = tween(durationMillis = 200),
                    )
                    val pillBorder: BorderStroke? = null

                    Box(
                        modifier = Modifier
                            .sizeIn(minWidth = FinanceSpacing.minTouchTarget, minHeight = 32.dp)
                            .clip(FinanceShapes.pill)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleStatus()
                            },
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Surface(
                            shape = FinanceShapes.pill,
                            color = pillBg,
                            border = pillBorder,
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = pillTextColor,
                                modifier = Modifier.padding(
                                    horizontal = FinanceSpacing.xs,
                                    vertical = 2.dp,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
