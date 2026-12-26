package com.nopalarip.kasflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.ExpenseStatus
import com.nopalarip.kasflow.domain.model.Income
import com.nopalarip.kasflow.domain.model.IncomeStatus
import com.nopalarip.kasflow.domain.util.DateUtils
import com.nopalarip.kasflow.domain.util.ReportAggregator
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.components.CategoryDonutChartCard
import com.nopalarip.kasflow.ui.components.CategoryIconMapper
import com.nopalarip.kasflow.ui.components.EmptyStateCard
import com.nopalarip.kasflow.ui.components.FinanceCard
import com.nopalarip.kasflow.ui.components.HeroCashflowCard
import com.nopalarip.kasflow.ui.components.TransactionRow
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor

private sealed interface RecentTimelineItem {
    val id: String
    val dateEpochMs: Long

    data class IncomeItem(val income: Income) : RecentTimelineItem {
        override val id: String = "inc_${income.id}"
        override val dateEpochMs: Long = income.dateEpochMs
    }

    data class ExpenseItem(val expense: Expense) : RecentTimelineItem {
        override val id: String = "exp_${expense.id}"
        override val dateEpochMs: Long = expense.dateEpochMs
    }
}

@Composable
fun DashboardScreen(
    incomes: List<Income>,
    expenses: List<Expense>,
    categories: List<Category>,
    onToggleIncomeStatus: (String) -> Unit,
    onToggleExpenseStatus: (String) -> Unit,
    onEditIncome: (Income) -> Unit,
    onEditExpense: (Expense) -> Unit,
    onOpenQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showFormulaInfo by remember { mutableStateOf(false) }

    val actualIncome = remember(incomes) {
        incomes.filter { it.status == IncomeStatus.DONE }.sumOf { it.amount }
    }
    val projectedIncome = remember(incomes) { incomes.sumOf { it.amount } }
    val pendingIncomeCount = remember(incomes) {
        incomes.count { it.status == IncomeStatus.PLANNED }
    }
    val actualExpense = remember(expenses) {
        expenses.filter { it.status == ExpenseStatus.DONE }.sumOf { it.amount }
    }
    val projectedExpense = remember(expenses) { expenses.sumOf { it.amount } }
    val plannedCount = remember(expenses) {
        expenses.count { it.status == ExpenseStatus.PLANNED }
    }
    val projectedRemaining = projectedIncome - projectedExpense
    val savingsRatioPercent = remember(incomes, expenses, categories) {
        ReportAggregator.calculateSavingsRatePercent(incomes, expenses, categories)
    }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val categorySpend = remember(expenses, categories) {
        ReportAggregator.aggregateCategorySpend(expenses, categories)
    }

    val timeline = remember(incomes, expenses) {
        (incomes.map { RecentTimelineItem.IncomeItem(it) } +
            expenses.map { RecentTimelineItem.ExpenseItem(it) })
            .sortedByDescending { it.dateEpochMs }
            .take(8)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = FinanceSpacing.md,
            end = FinanceSpacing.md,
            top = FinanceSpacing.sm,
            bottom = FinanceSpacing.listBottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(FinanceSpacing.sm),
    ) {
        item(key = "hero_cashflow") {
            HeroCashflowCard(
                totalIncome = actualIncome,
                totalExpense = actualExpense,
                title = "Saldo Aktual",
                projectedRemaining = projectedRemaining,
                incomeLabel = "Pemasukan Aktual",
                expenseLabel = "Pengeluaran Aktual",
                savingsRatioPercent = savingsRatioPercent,
                onInfoClick = { showFormulaInfo = true },
            )
        }

        item(key = "kpi_projection_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.sm),
            ) {
                FinanceCard(
                    modifier = Modifier.weight(1f),
                    shape = FinanceShapes.lg,
                    contentPadding = PaddingValues(FinanceSpacing.md),
                ) {
                    Text(
                        text = "Perkiraan Pemasukan",
                        style = MaterialTheme.typography.bodySmall,
                        color = FinanceTheme.colors.onSurfaceMuted,
                    )
                    Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                    Text(
                        text = RupiahFormatter.formatRupiah(projectedIncome),
                        style = FinanceTheme.numbers.amountCard,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (pendingIncomeCount > 0) "$pendingIncomeCount belum cair" else "Semua Cair",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (pendingIncomeCount > 0) {
                            FinanceTheme.colors.planned
                        } else {
                            FinanceTheme.colors.income
                        },
                    )
                }

                FinanceCard(
                    modifier = Modifier.weight(1f),
                    shape = FinanceShapes.lg,
                    contentPadding = PaddingValues(FinanceSpacing.md),
                ) {
                    Text(
                        text = "Perkiraan Pengeluaran",
                        style = MaterialTheme.typography.bodySmall,
                        color = FinanceTheme.colors.onSurfaceMuted,
                    )
                    Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                    Text(
                        text = RupiahFormatter.formatRupiah(projectedExpense),
                        style = FinanceTheme.numbers.amountCard,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (plannedCount > 0) "$plannedCount belum lunas" else "Semua Lunas",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (plannedCount > 0) {
                            FinanceTheme.colors.planned
                        } else {
                            FinanceTheme.colors.income
                        },
                    )
                }
            }
        }

        if (categorySpend.isNotEmpty()) {
            item(key = "dashboard_donut") {
                CategoryDonutChartCard(
                    title = "Distribusi Pengeluaran",
                    summaries = categorySpend,
                )
            }
        }

        item(key = "recent_header") {
            Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
            Text(
                text = "Transaksi Terbaru",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (timeline.isEmpty()) {
            item(key = "dashboard_empty") {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    title = "Belum ada transaksi di bulan ini.",
                    subtitle = "Catat pemasukan atau pengeluaran pertamamu untuk melihat ringkasan cashflow.",
                    ctaLabel = "Tambah Transaksi",
                    onCtaClick = onOpenQuickAdd,
                )
            }
        } else {
            items(timeline, key = { it.id }) { item ->
                when (item) {
                    is RecentTimelineItem.IncomeItem -> {
                        val inc = item.income
                        TransactionRow(
                            title = inc.source,
                            subtitle = inc.description.ifBlank { "Pemasukan" },
                            dateText = DateUtils.formatShortDateId(inc.dateEpochMs),
                            amount = inc.amount,
                            isIncome = true,
                            icon = Icons.Rounded.Work,
                            tintColor = FinanceTheme.colors.income,
                            incomeStatus = inc.status,
                            onToggleStatus = { onToggleIncomeStatus(inc.id) },
                            onClick = { onEditIncome(inc) },
                        )
                    }

                    is RecentTimelineItem.ExpenseItem -> {
                        val exp = item.expense
                        val cat = categoryMap[exp.categoryId]
                        TransactionRow(
                            title = exp.description.ifBlank { cat?.name ?: "Pengeluaran" },
                            subtitle = cat?.name ?: "Kategori",
                            dateText = DateUtils.formatShortDateId(exp.dateEpochMs),
                            amount = exp.amount,
                            isIncome = false,
                            icon = CategoryIconMapper.resolve(cat?.iconName ?: "Coffee"),
                            tintColor = parseHexColor(cat?.colorHex ?: "#94A3B8"),
                            status = exp.status,
                            onToggleStatus = { onToggleExpenseStatus(exp.id) },
                            onClick = { onEditExpense(exp) },
                        )
                    }
                }
            }
        }
    }

    if (showFormulaInfo) {
        AlertDialog(
            onDismissRequest = { showFormulaInfo = false },
            shape = FinanceShapes.lg,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Aktual vs Perkiraan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                Text(
                    text = "Saldo Aktual dihitung dari pemasukan berstatus Cair dikurangi pengeluaran berstatus Lunas. Perkiraan Sisa Bulan Ini ikut memperhitungkan pemasukan Belum Cair dan pengeluaran Belum Lunas. Rasio Tabungan dihitung dari porsi pengeluaran kategori Tabungan terhadap total perkiraan pemasukan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(onClick = { showFormulaInfo = false }) {
                    Text("Mengerti", style = MaterialTheme.typography.labelMedium)
                }
            },
        )
    }
}
