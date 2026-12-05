package com.nopalarip.kasflow.domain.model

data class Income(
    val id: String,
    val source: String,
    val description: String,
    val amount: Long,
    val dateEpochMs: Long,
    val monthKey: String,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
)
