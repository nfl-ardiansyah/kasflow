package com.nopalarip.kasflow.domain.util

import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.CategoryIcons
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.Income
import kotlin.math.roundToInt

data class CategorySpendSummary(
    val categoryId: String,
    val categoryName: String,
    val colorHex: String,
    val iconName: String,
    val totalAmount: Long,
    val percentage: Int,
)

data class MonthlyTrendPoint(
    val monthNumber: Int,
    val monthShortLabel: String,
    val monthKey: String,
    val totalIncome: Long,
    val totalExpense: Long,
)

object ReportAggregator {

    fun aggregateCategorySpend(
        expenses: List<Expense>,
        categories: List<Category>,
    ): List<CategorySpendSummary> {
        if (expenses.isEmpty()) return emptyList()
        val totalExpense = expenses.sumOf { it.amount }
        if (totalExpense <= 0L) return emptyList()

        val categoryMap = categories.associateBy { it.id }

        return expenses
            .groupBy { it.categoryId }
            .map { (categoryId, items) ->
                val sum = items.sumOf { it.amount }
                val cat = categoryMap[categoryId]
                CategorySpendSummary(
                    categoryId = categoryId,
                    categoryName = cat?.name ?: categoryId,
                    colorHex = cat?.colorHex ?: CategoryIcons.DEFAULT_COLOR_HEX,
                    iconName = cat?.iconName ?: CategoryIcons.DEFAULT_ICON,
                    totalAmount = sum,
                    percentage = ((sum * 100.0) / totalExpense).roundToInt().coerceIn(0, 100),
                )
            }
            .sortedByDescending { it.totalAmount }
    }

    fun aggregateYearlyTrend(
        year: Int,
        incomes: List<Income>,
        expenses: List<Expense>,
    ): List<MonthlyTrendPoint> {
        val incomeByMonth = incomes.groupBy { it.monthKey }
            .mapValues { (_, items) -> items.sumOf { it.amount } }
        val expenseByMonth = expenses.groupBy { it.monthKey }
            .mapValues { (_, items) -> items.sumOf { it.amount } }

        return (1..12).map { month ->
            val monthKey = DateUtils.toMonthKey(year, month)
            MonthlyTrendPoint(
                monthNumber = month,
                monthShortLabel = DateUtils.MONTH_NAMES_ID[month - 1],
                monthKey = monthKey,
                totalIncome = incomeByMonth[monthKey] ?: 0L,
                totalExpense = expenseByMonth[monthKey] ?: 0L,
            )
        }
    }

    /**
     * Menghitung Rasio Tabungan parity dengan `remaster/src/pages/ReportsPage.jsx`:
     * persentase pengeluaran di kategori "Tabungan" / "savings" terhadap total pemasukan.
     */
    fun calculateSavingsRatePercent(
        incomes: List<Income>,
        expenses: List<Expense>,
        categories: List<Category>,
    ): Int? {
        val totalIncome = incomes.sumOf { it.amount }
        if (totalIncome <= 0L) return null

        val categoryMap = categories.associateBy { it.id }
        val totalSavingsExpense = expenses
            .filter { exp ->
                val catId = exp.categoryId.lowercase()
                val catName = categoryMap[exp.categoryId]?.name?.lowercase().orEmpty()
                catId == "savings" || catId.contains("tabungan") || catName.contains("tabungan")
            }
            .sumOf { it.amount }

        return ((totalSavingsExpense * 100.0) / totalIncome).roundToInt()
    }
}
