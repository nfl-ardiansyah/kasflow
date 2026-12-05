package com.nopalarip.kasflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.Income
import com.nopalarip.kasflow.domain.util.DateUtils
import com.nopalarip.kasflow.domain.util.ReportAggregator
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.components.CategoryDonutChartCard
import com.nopalarip.kasflow.ui.components.EmptyStateCard
import com.nopalarip.kasflow.ui.components.FinanceCard
import com.nopalarip.kasflow.ui.components.HeroCashflowCard
import com.nopalarip.kasflow.ui.components.MonthlyBarChartCard
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun ReportsScreen(
    selectedYear: Int,
    onPrevYear: () -> Unit,
    onNextYear: () -> Unit,
    yearlyIncomes: List<Income>,
    yearlyExpenses: List<Expense>,
    categories: List<Category>,
    modifier: Modifier = Modifier,
) {
    val totalIncome = remember(yearlyIncomes) { yearlyIncomes.sumOf { it.amount } }
    val totalExpense = remember(yearlyExpenses) { yearlyExpenses.sumOf { it.amount } }

    val yearlyTrend = remember(selectedYear, yearlyIncomes, yearlyExpenses) {
        ReportAggregator.aggregateYearlyTrend(selectedYear, yearlyIncomes, yearlyExpenses)
    }
    val yearlySavingsRatio = remember(yearlyIncomes, yearlyExpenses, categories) {
        ReportAggregator.calculateSavingsRatePercent(yearlyIncomes, yearlyExpenses, categories)
    }
    val yearlyCategorySpend = remember(yearlyExpenses, categories) {
        ReportAggregator.aggregateCategorySpend(yearlyExpenses, categories)
    }
    val activeMonths = remember(yearlyTrend) {
        yearlyTrend.filter { it.totalIncome > 0L || it.totalExpense > 0L }.reversed()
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
        item(key = "year_selector") {
            FinanceCard(modifier = Modifier.fillMaxWidth(), shape = FinanceShapes.lg) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onPrevYear,
                        modifier = Modifier.sizeIn(
                            minWidth = FinanceSpacing.minTouchTarget,
                            minHeight = FinanceSpacing.minTouchTarget,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Tahun sebelumnya",
                        )
                    }
                    Text(
                        text = "Tahun $selectedYear",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(
                        onClick = onNextYear,
                        modifier = Modifier.sizeIn(
                            minWidth = FinanceSpacing.minTouchTarget,
                            minHeight = FinanceSpacing.minTouchTarget,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Tahun berikutnya",
                        )
                    }
                }
            }
        }

        item(key = "year_hero") {
            HeroCashflowCard(
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                savingsRatioPercent = yearlySavingsRatio,
            )
        }

        if (activeMonths.isEmpty()) {
            item(key = "reports_empty") {
                EmptyStateCard(
                    icon = Icons.Rounded.BarChart,
                    title = "Belum ada data laporan di $selectedYear.",
                    subtitle = "Catat pemasukan dan pengeluaran untuk melihat tren bulanan di tahun ini.",
                )
            }
        } else {
            item(key = "yearly_bar_chart") {
                MonthlyBarChartCard(
                    title = "Tren 12 Bulan ($selectedYear)",
                    points = yearlyTrend,
                )
            }

            if (yearlyCategorySpend.isNotEmpty()) {
                item(key = "yearly_donut_chart") {
                    CategoryDonutChartCard(
                        title = "Rekap Pengeluaran per Kategori",
                        summaries = yearlyCategorySpend,
                    )
                }
            }

            item(key = "monthly_breakdown_header") {
                Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                Text(
                    text = "Ringkasan per Bulan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            items(activeMonths, key = { it.monthKey }) { point ->
                val monthNet = point.totalIncome - point.totalExpense
                FinanceCard(modifier = Modifier.fillMaxWidth(), shape = FinanceShapes.md) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = DateUtils.formatMonthLabelId(point.monthKey),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = RupiahFormatter.formatRupiah(monthNet),
                            style = FinanceTheme.numbers.amountRow,
                            color = if (monthNet >= 0L) {
                                FinanceTheme.colors.income
                            } else {
                                FinanceTheme.colors.expense
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Masuk: ${RupiahFormatter.formatRupiah(point.totalIncome)}",
                            style = FinanceTheme.numbers.percentage,
                            color = FinanceTheme.colors.income,
                        )
                        Text(
                            text = "Keluar: ${RupiahFormatter.formatRupiah(point.totalExpense)}",
                            style = FinanceTheme.numbers.percentage,
                            color = FinanceTheme.colors.expense,
                        )
                    }
                }
            }
        }
    }
}
