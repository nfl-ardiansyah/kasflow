package com.nopalarip.kasflow.domain.model

data class Budget(
    val categoryId: String,
    val monthKey: String,
    val limitAmount: Long,
    val updatedAtEpochMs: Long,
)
