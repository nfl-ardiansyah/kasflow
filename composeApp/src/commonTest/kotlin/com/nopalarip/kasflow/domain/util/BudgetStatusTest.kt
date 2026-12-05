package com.nopalarip.kasflow.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals

class BudgetStatusTest {

    @Test
    fun evaluateHealth_matchesThresholds() {
        assertEquals(BudgetHealth.SAFE, BudgetStatus.evaluateHealth(800_000L, 1_000_000L))
        assertEquals(BudgetHealth.WARNING, BudgetStatus.evaluateHealth(800_001L, 1_000_000L))
        assertEquals(BudgetHealth.WARNING, BudgetStatus.evaluateHealth(1_000_000L, 1_000_000L))
        assertEquals(BudgetHealth.OVER, BudgetStatus.evaluateHealth(1_000_001L, 1_000_000L))
    }
}
