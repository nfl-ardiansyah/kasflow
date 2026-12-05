package com.nopalarip.kasflow.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun HeroCashflowCard(
    totalIncome: Long,
    totalExpense: Long,
    modifier: Modifier = Modifier,
    title: String = "Selisih Cashflow",
    projectedRemaining: Long? = null,
    incomeLabel: String = "Pemasukan",
    expenseLabel: String = "Pengeluaran",
    savingsRatioPercent: Int? = null,
    onInfoClick: (() -> Unit)? = null,
) {
    val netCashflow = totalIncome - totalExpense

    val netColor = when {
        netCashflow > 0L -> FinanceTheme.colors.income
        netCashflow < 0L -> FinanceTheme.colors.expense
        else -> MaterialTheme.colorScheme.onSurface
    }

    val ratioContainer = when {
        savingsRatioPercent == null -> MaterialTheme.colorScheme.surfaceVariant
        savingsRatioPercent >= 20 -> FinanceTheme.colors.incomeContainer
        savingsRatioPercent >= 10 -> FinanceTheme.colors.budgetWarn.copy(alpha = 0.16f)
        savingsRatioPercent >= 0 -> MaterialTheme.colorScheme.primaryContainer
        else -> FinanceTheme.colors.expenseContainer
    }

    val ratioTextColor = when {
        savingsRatioPercent == null -> FinanceTheme.colors.onSurfaceMuted
        savingsRatioPercent >= 20 -> FinanceTheme.colors.income
        savingsRatioPercent >= 10 -> FinanceTheme.colors.budgetWarnOnSurface
        savingsRatioPercent >= 0 -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> FinanceTheme.colors.expense
    }

    FinanceCard(
        modifier = modifier.fillMaxWidth(),
        shape = FinanceShapes.xl,
        contentPadding = PaddingValues(FinanceSpacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.xxs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                if (onInfoClick != null) {
                    IconButton(
                        onClick = onInfoClick,
                        modifier = Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Info rumus saldo",
                            tint = FinanceTheme.colors.onSurfaceMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            Surface(
                shape = FinanceShapes.pill,
                color = ratioContainer,
            ) {
                Text(
                    text = if (savingsRatioPercent != null) {
                        "Rasio Tabungan $savingsRatioPercent%"
                    } else {
                        "Rasio Tabungan —"
                    },
                    style = FinanceTheme.numbers.percentage,
                    color = ratioTextColor,
                    modifier = Modifier.padding(
                        horizontal = FinanceSpacing.sm,
                        vertical = FinanceSpacing.xxs,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(FinanceSpacing.xxs))

        Text(
            text = RupiahFormatter.formatRupiah(netCashflow),
            style = FinanceTheme.numbers.amountHero,
            color = netColor,
        )

        if (projectedRemaining != null) {
            Spacer(modifier = Modifier.height(FinanceSpacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Perkiraan sisa bulan ini",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Text(
                    text = RupiahFormatter.formatRupiah(projectedRemaining),
                    style = FinanceTheme.numbers.amountRow,
                    color = if (projectedRemaining >= 0L) {
                        FinanceTheme.colors.income
                    } else {
                        FinanceTheme.colors.expense
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(FinanceSpacing.md))

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Spacer(modifier = Modifier.height(FinanceSpacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.md),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = incomeLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                Text(
                    text = RupiahFormatter.formatRupiah(totalIncome),
                    style = FinanceTheme.numbers.amountCard,
                    color = FinanceTheme.colors.income,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expenseLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                Text(
                    text = RupiahFormatter.formatRupiah(totalExpense),
                    style = FinanceTheme.numbers.amountCard,
                    color = FinanceTheme.colors.expense,
                )
            }
        }
    }
}
