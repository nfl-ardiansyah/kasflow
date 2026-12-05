package com.nopalarip.kasflow.domain.model

data class Category(
    val id: String,
    val name: String,
    val colorHex: String,
    val iconName: String,
    val isDefault: Boolean = false,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
)
