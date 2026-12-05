package com.nopalarip.kasflow.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ValidatorsTest {

    @Test
    fun validateAmount_acceptsValidPositiveAmounts() {
        assertEquals(1L, Validators.validateAmount(1L))
        assertEquals(50_000L, Validators.validateAmount(50_000L))
        assertEquals(Validators.MAX_AMOUNT, Validators.validateAmount(Validators.MAX_AMOUNT))
    }

    @Test
    fun validateAmount_rejectsZeroNegativeAndOverflow() {
        assertFailsWith<IllegalArgumentException> { Validators.validateAmount(0L) }
        assertFailsWith<IllegalArgumentException> { Validators.validateAmount(-100L) }
        assertFailsWith<IllegalArgumentException> { Validators.validateAmount(Validators.MAX_AMOUNT + 1L) }
    }

    @Test
    fun validateBudgetAmount_allowsZeroAndRejectsNegativeOrOverflow() {
        assertEquals(0L, Validators.validateBudgetAmount(0L))
        assertEquals(1_500_000L, Validators.validateBudgetAmount(1_500_000L))
        assertFailsWith<IllegalArgumentException> { Validators.validateBudgetAmount(-1L) }
        assertFailsWith<IllegalArgumentException> { Validators.validateBudgetAmount(Validators.MAX_AMOUNT + 1L) }
    }

    @Test
    fun validateStrings_enforceTrimmingAndMaxLength() {
        assertEquals("Makan", Validators.validateCategoryName("  Makan  "))
        assertFailsWith<IllegalArgumentException> { Validators.validateCategoryName("   ") }
        assertFailsWith<IllegalArgumentException> {
            Validators.validateCategoryName("a".repeat(Validators.MAX_CATEGORY_NAME_LENGTH + 1))
        }

        assertEquals("Gaji", Validators.validateSource(" Gaji "))
        assertFailsWith<IllegalArgumentException> { Validators.validateSource("") }
        assertFailsWith<IllegalArgumentException> {
            Validators.validateSource("s".repeat(Validators.MAX_SOURCE_LENGTH + 1))
        }

        assertEquals("Catatan", Validators.validateDescription(" Catatan "))
        assertFailsWith<IllegalArgumentException> {
            Validators.validateDescription("d".repeat(Validators.MAX_DESCRIPTION_LENGTH + 1))
        }
    }
}
