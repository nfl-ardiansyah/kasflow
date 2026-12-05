package com.nopalarip.kasflow.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.util.BudgetHealth
import com.nopalarip.kasflow.domain.util.BudgetStatus
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun BudgetProgressCard(
    categoryName: String,
    icon: ImageVector,
    categoryTint: Color,
    spentAmount: Long,
    limitAmount: Long,
    modifier: Modifier = Modifier,
) {
    val health = BudgetStatus.evaluateHealth(spentAmount, limitAmount)
    val percent = BudgetStatus.calculatePercentage(spentAmount, limitAmount)
    val rawFraction = if (limitAmount > 0L) {
        (spentAmount.toFloat() / limitAmount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val animatedFraction by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = tween(durationMillis = 300),
    )

    val targetBarColor = when (health) {
        BudgetHealth.SAFE -> FinanceTheme.colors.budgetSafe
        BudgetHealth.WARNING -> FinanceTheme.colors.budgetWarn
        BudgetHealth.OVER -> FinanceTheme.colors.budgetOver
    }
    val targetStatusTextColor = when (health) {
        BudgetHealth.SAFE -> FinanceTheme.colors.budgetSafe
        BudgetHealth.WARNING -> FinanceTheme.colors.budgetWarnOnSurface
        BudgetHealth.OVER -> FinanceTheme.colors.budgetOver
    }

    val barColor by animateColorAsState(targetValue = targetBarColor, animationSpec = tween(250))
    val remaining = limitAmount - spentAmount

    FinanceCard(
        modifier = modifier.fillMaxWidth(),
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
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(FinanceShapes.sm)
                        .background(categoryTint.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = categoryTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(FinanceSpacing.sm))
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(FinanceSpacing.xs))

            Text(
                text = if (remaining >= 0L) {
                    "Sisa ${RupiahFormatter.formatRupiah(remaining)}"
                } else {
                    "Lebih ${RupiahFormatter.formatRupiah(-remaining)}"
                },
                style = FinanceTheme.numbers.amountRow,
                color = targetStatusTextColor,
            )
        }

        Spacer(modifier = Modifier.height(FinanceSpacing.sm))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(FinanceShapes.pill)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFraction)
                    .clip(FinanceShapes.pill)
                    .background(barColor),
            )
        }

        Spacer(modifier = Modifier.height(FinanceSpacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${RupiahFormatter.formatRupiah(spentAmount)} / ${RupiahFormatter.formatRupiah(limitAmount)}",
                style = FinanceTheme.numbers.percentage,
                color = FinanceTheme.colors.onSurfaceMuted,
            )
            Text(
                text = "$percent%",
                style = FinanceTheme.numbers.percentage,
                color = targetStatusTextColor,
            )
        }
    }
}
