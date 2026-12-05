package com.nopalarip.kasflow.domain.util

import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.ExpenseStatus

enum class ExpenseSortField {
    DATE_ADDED,
    AMOUNT,
    ALPHABETICAL,
}

enum class SortDirection {
    DESC,
    ASC,
}

data class ExpenseFilterState(
    val status: ExpenseStatus? = null,
    val categoryId: String? = null,
    val sortField: ExpenseSortField = ExpenseSortField.DATE_ADDED,
    val sortDirection: SortDirection = SortDirection.DESC,
) {
    val hasCustomSort: Boolean
        get() = sortField != ExpenseSortField.DATE_ADDED || sortDirection != SortDirection.DESC

    val activeCount: Int
        get() = listOf(
            status != null,
            categoryId != null,
            hasCustomSort,
        ).count { it }
}

object ExpenseFilterSort {

    fun apply(
        expenses: List<Expense>,
        categories: List<Category>,
        searchQuery: String,
        state: ExpenseFilterState,
    ): List<Expense> {
        val categoryMap = categories.associateBy { it.id }
        val q = searchQuery.trim()

        val filtered = expenses.filter { exp ->
            val matchesStatus = state.status == null || exp.status == state.status
            val matchesCategory = state.categoryId == null || exp.categoryId == state.categoryId
            val catName = categoryMap[exp.categoryId]?.name.orEmpty()
            val matchesQuery = q.isEmpty() ||
                exp.description.contains(q, ignoreCase = true) ||
                catName.contains(q, ignoreCase = true)
            matchesStatus && matchesCategory && matchesQuery
        }

        return when (state.sortField) {
            ExpenseSortField.DATE_ADDED -> when (state.sortDirection) {
                SortDirection.DESC -> filtered.sortedWith(
                    compareByDescending<Expense> { it.dateEpochMs }
                        .thenByDescending { it.updatedAtEpochMs },
                )

                SortDirection.ASC -> filtered.sortedWith(
                    compareBy<Expense> { it.dateEpochMs }
                        .thenBy { it.updatedAtEpochMs },
                )
            }

            ExpenseSortField.AMOUNT -> when (state.sortDirection) {
                SortDirection.DESC -> filtered.sortedByDescending { it.amount }
                SortDirection.ASC -> filtered.sortedBy { it.amount }
            }

            ExpenseSortField.ALPHABETICAL -> {
                val labelOf: (Expense) -> String = { exp ->
                    exp.description.ifBlank { categoryMap[exp.categoryId]?.name.orEmpty() }.lowercase()
                }
                when (state.sortDirection) {
                    SortDirection.ASC -> filtered.sortedBy(labelOf)
                    SortDirection.DESC -> filtered.sortedByDescending(labelOf)
                }
            }
        }
    }
}
