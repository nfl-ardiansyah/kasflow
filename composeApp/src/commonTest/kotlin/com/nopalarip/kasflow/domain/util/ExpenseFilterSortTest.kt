package com.nopalarip.kasflow.domain.util

import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.ExpenseStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseFilterSortTest {

    private val categories = listOf(
        Category("c1", "Dapur", "#FF647C", "ShoppingBag", isDefault = true, updatedAtEpochMs = 1L),
        Category("c2", "Transportasi", "#94A3B8", "Car", isDefault = true, updatedAtEpochMs = 1L),
    )

    private val sample = listOf(
        Expense("e1", "c2", "Bensin", 50_000L, 1_000L, "2026-12", ExpenseStatus.DONE, updatedAtEpochMs = 1L),
        Expense("e2", "c1", "Apel", 120_000L, 3_000L, "2026-12", ExpenseStatus.PLANNED, updatedAtEpochMs = 2L),
        Expense("e3", "c1", "Coklat", 25_000L, 2_000L, "2026-12", ExpenseStatus.DONE, updatedAtEpochMs = 3L),
    )

    @Test
    fun sortByAmount_ascAndDesc() {
        val desc = ExpenseFilterSort.apply(
            sample,
            categories,
            "",
            ExpenseFilterState(sortField = ExpenseSortField.AMOUNT, sortDirection = SortDirection.DESC),
        )
        assertEquals(listOf("e2", "e1", "e3"), desc.map { it.id })

        val asc = ExpenseFilterSort.apply(
            sample,
            categories,
            "",
            ExpenseFilterState(sortField = ExpenseSortField.AMOUNT, sortDirection = SortDirection.ASC),
        )
        assertEquals(listOf("e3", "e1", "e2"), asc.map { it.id })
    }

    @Test
    fun sortByDate_andAlphabetical_ascAndDesc() {
        val dateAsc = ExpenseFilterSort.apply(
            sample,
            categories,
            "",
            ExpenseFilterState(sortField = ExpenseSortField.DATE_ADDED, sortDirection = SortDirection.ASC),
        )
        assertEquals(listOf("e1", "e3", "e2"), dateAsc.map { it.id })

        val alphaAsc = ExpenseFilterSort.apply(
            sample,
            categories,
            "",
            ExpenseFilterState(sortField = ExpenseSortField.ALPHABETICAL, sortDirection = SortDirection.ASC),
        )
        assertEquals(listOf("e2", "e1", "e3"), alphaAsc.map { it.id })

        val alphaDesc = ExpenseFilterSort.apply(
            sample,
            categories,
            "",
            ExpenseFilterState(sortField = ExpenseSortField.ALPHABETICAL, sortDirection = SortDirection.DESC),
        )
        assertEquals(listOf("e3", "e1", "e2"), alphaDesc.map { it.id })
    }

    @Test
    fun activeCount_reflectsStatusCategoryAndNonDefaultSort() {
        assertEquals(0, ExpenseFilterState().activeCount)
        assertEquals(1, ExpenseFilterState(status = ExpenseStatus.PLANNED).activeCount)
        assertEquals(
            3,
            ExpenseFilterState(
                status = ExpenseStatus.DONE,
                categoryId = "c1",
                sortField = ExpenseSortField.AMOUNT,
                sortDirection = SortDirection.ASC,
            ).activeCount,
        )
    }
}
