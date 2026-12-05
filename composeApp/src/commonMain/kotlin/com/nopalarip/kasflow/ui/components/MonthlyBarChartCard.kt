package com.nopalarip.kasflow.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.util.MonthlyTrendPoint
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun MonthlyBarChartCard(
    title: String,
    points: List<MonthlyTrendPoint>,
    modifier: Modifier = Modifier,
) {
    val maxVal = points.maxOfOrNull { maxOf(it.totalIncome, it.totalExpense) } ?: 0L
    val heightProgress = remember(points) { Animatable(0f) }

    LaunchedEffect(points) {
        heightProgress.snapTo(0f)
        heightProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        )
    }

    val incomeColor = FinanceTheme.colors.income
    val expenseColor = FinanceTheme.colors.expense
    val gridColor = MaterialTheme.colorScheme.outline

    FinanceCard(
        modifier = modifier.fillMaxWidth(),
        shape = FinanceShapes.lg,
        contentPadding = PaddingValues(FinanceSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.sm)) {
                LegendDot(color = incomeColor, label = "Masuk")
                LegendDot(color = expenseColor, label = "Keluar")
            }
        }

        Spacer(modifier = Modifier.height(FinanceSpacing.md))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
        ) {
            val chartHeight = size.height
            val slotCount = points.size.coerceAtLeast(1)
            val slotWidth = size.width / slotCount
            val barWidth = (slotWidth * 0.28f).coerceIn(4.dp.toPx(), 12.dp.toPx())
            val barGap = 2.dp.toPx()
            val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

            // Baseline and mid gridline
            drawLine(
                color = gridColor,
                start = Offset(0f, chartHeight),
                end = Offset(size.width, chartHeight),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = gridColor.copy(alpha = 0.4f),
                start = Offset(0f, chartHeight * 0.5f),
                end = Offset(size.width, chartHeight * 0.5f),
                strokeWidth = 1.dp.toPx(),
            )

            if (maxVal > 0L) {
                val progress = heightProgress.value
                points.forEachIndexed { index, point ->
                    val centerX = index * slotWidth + slotWidth / 2f

                    val incHeight = ((point.totalIncome.toFloat() / maxVal.toFloat()) * chartHeight * progress)
                        .let { if (point.totalIncome > 0L) it.coerceAtLeast(3.dp.toPx()) else 0f }
                    val expHeight = ((point.totalExpense.toFloat() / maxVal.toFloat()) * chartHeight * progress)
                        .let { if (point.totalExpense > 0L) it.coerceAtLeast(3.dp.toPx()) else 0f }

                    if (incHeight > 0f) {
                        drawRoundRect(
                            color = incomeColor,
                            topLeft = Offset(centerX - barWidth - barGap / 2f, chartHeight - incHeight),
                            size = Size(barWidth, incHeight),
                            cornerRadius = corner,
                        )
                    }
                    if (expHeight > 0f) {
                        drawRoundRect(
                            color = expenseColor,
                            topLeft = Offset(centerX + barGap / 2f, chartHeight - expHeight),
                            size = Size(barWidth, expHeight),
                            cornerRadius = corner,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(FinanceSpacing.xs))

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { point ->
                Text(
                    text = point.monthShortLabel.take(1),
                    style = FinanceTheme.numbers.percentage,
                    color = FinanceTheme.colors.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: androidx.compose.ui.graphics.Color,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(FinanceSpacing.xxs))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = FinanceTheme.colors.onSurfaceMuted,
        )
    }
}
