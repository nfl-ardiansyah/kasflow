package com.nopalarip.kasflow.domain.util

enum class BudgetHealth {
    SAFE,     // <= 80%
    WARNING,  // 81% - 100%
    OVER,     // > 100%
}

object BudgetStatus {
    fun evaluateHealth(spentAmount: Long, limitAmount: Long): BudgetHealth {
        if (limitAmount <= 0L) {
            return if (spentAmount > 0L) BudgetHealth.OVER else BudgetHealth.SAFE
        }
        return when {
            spentAmount > limitAmount -> BudgetHealth.OVER
            spentAmount * 100L <= limitAmount * 80L -> BudgetHealth.SAFE
            else -> BudgetHealth.WARNING
        }
    }

    fun calculatePercentage(spentAmount: Long, limitAmount: Long): Int {
        if (limitAmount <= 0L) return if (spentAmount > 0L) 100 else 0
        return ((spentAmount * 100.0) / limitAmount).toInt().coerceAtLeast(0)
    }
}
