package com.nopalarip.kasflow.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class IncomeStatusTest {

    @Test
    fun fromRaw_mapsPlannedVariantsAndDefaultsToDone() {
        assertEquals(IncomeStatus.PLANNED, IncomeStatus.fromRaw("PLANNED"))
        assertEquals(IncomeStatus.PLANNED, IncomeStatus.fromRaw("planned"))
        assertEquals(IncomeStatus.PLANNED, IncomeStatus.fromRaw("PENDING"))
        assertEquals(IncomeStatus.PLANNED, IncomeStatus.fromRaw("BELUM_CAIR"))
        assertEquals(IncomeStatus.DONE, IncomeStatus.fromRaw("DONE"))
        assertEquals(IncomeStatus.DONE, IncomeStatus.fromRaw(null))
        assertEquals(IncomeStatus.DONE, IncomeStatus.fromRaw(""))
    }
}
