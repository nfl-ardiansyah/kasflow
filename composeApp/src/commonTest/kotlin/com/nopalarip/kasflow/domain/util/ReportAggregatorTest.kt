package com.nopalarip.kasflow.domain.util

import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.Income
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReportAggregatorTest {

    @Test
    fun aggregateCategorySpend_sortsDescendingAndComputesPercentages() {
        val categories = listOf(
            Category("dapur", "Kebutuhan Dapur", "#FF647C", "ShoppingBag", isDefault = true, updatedAtEpochMs = 1L),
            Category("transport", "Transportasi", "#94A3B8", "Car", isDefault = true, updatedAtEpochMs = 1L),
        )
        val expenses = listOf(
            Expense("e1", "transport", "Bensin", 100_000L, 1000L, "2026-12", updatedAtEpochMs = 1L),
            Expense("e2", "dapur", "Sayur", 300_000L, 2000L, "2026-12", updatedAtEpochMs = 1L),
            Expense("e3", "dapur", "Beras", 100_000L, 3000L, "2026-12", updatedAtEpochMs = 1L),
        )

        val result = ReportAggregator.aggregateCategorySpend(expenses, categories)
        assertEquals(2, result.size)
        assertEquals("dapur", result[0].categoryId)
        assertEquals(400_000L, result[0].totalAmount)
        assertEquals(80, result[0].percentage)
        assertEquals("transport", result[1].categoryId)
        assertEquals(100_000L, result[1].totalAmount)
        assertEquals(20, result[1].percentage)
    }

    @Test
    fun aggregateCategorySpend_emptyExpensesReturnsEmptyList() {
        assertTrue(ReportAggregator.aggregateCategorySpend(emptyList(), emptyList()).isEmpty())
    }

    @Test
    fun aggregateYearlyTrend_alwaysReturnsTwelveMonthsJanThroughDes() {
        val incomes = listOf(
            Income("i1", "Gaji", "", 5_000_000L, 1000L, "2026-03", updatedAtEpochMs = 1L),
            Income("i2", "Bonus", "", 2_000_000L, 2000L, "2026-12", updatedAtEpochMs = 1L),
        )
        val expenses = listOf(
            Expense("e1", "dapur", "Belanja", 1_500_000L, 1000L, "2026-03", updatedAtEpochMs = 1L),
        )

        val trend = ReportAggregator.aggregateYearlyTrend(2026, incomes, expenses)
        assertEquals(12, trend.size)
        assertEquals("Jan", trend.first().monthShortLabel)
        assertEquals("2026-01", trend.first().monthKey)
        assertEquals(0L, trend.first().totalIncome)

        val march = trend[2]
        assertEquals("Mar", march.monthShortLabel)
        assertEquals(5_000_000L, march.totalIncome)
        assertEquals(1_500_000L, march.totalExpense)

        val dec = trend[11]
        assertEquals("Des", dec.monthShortLabel)
        assertEquals(2_000_000L, dec.totalIncome)
    }

    @Test
    fun calculateSavingsRatePercent_matchesWebSavingsCategoryFormula() {
        val categories = listOf(
            Category("cat-tab", "Tabungan & Investasi", "#2563EB", "PiggyBank", isDefault = false, updatedAtEpochMs = 1L),
            Category("dapur", "Kebutuhan Dapur", "#FF647C", "ShoppingBag", isDefault = true, updatedAtEpochMs = 1L),
        )
        val incomes = listOf(
            Income("i1", "Gaji", "", 10_000_000L, 1000L, "2026-12", updatedAtEpochMs = 1L),
        )
        val expenses = listOf(
            Expense("e1", "cat-tab", "Reksa dana", 2_200_000L, 1000L, "2026-12", updatedAtEpochMs = 1L),
            Expense("e2", "dapur", "Belanja", 3_000_000L, 1000L, "2026-12", updatedAtEpochMs = 1L),
        )

        assertEquals(22, ReportAggregator.calculateSavingsRatePercent(incomes, expenses, categories))
        assertEquals(
            0,
            ReportAggregator.calculateSavingsRatePercent(
                incomes,
                listOf(Expense("e2", "dapur", "Belanja", 3_000_000L, 1000L, "2026-12", updatedAtEpochMs = 1L)),
                categories,
            ),
        )
        assertEquals(null, ReportAggregator.calculateSavingsRatePercent(emptyList(), expenses, categories))
    }
}
