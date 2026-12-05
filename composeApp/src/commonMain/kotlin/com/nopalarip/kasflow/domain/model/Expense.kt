package com.nopalarip.kasflow.domain.model

enum class ExpenseStatus(val rawValue: String) {
    DONE("DONE"),
    PLANNED("PLANNED");

    companion object {
        fun fromRaw(raw: String?): ExpenseStatus {
            return when (raw?.trim()?.uppercase()) {
                "PLANNED", "PENDING", "UNPAID" -> PLANNED
                else -> DONE
            }
        }
    }
}

data class Expense(
    val id: String,
    val categoryId: String,
    val description: String,
    val amount: Long,
    val dateEpochMs: Long,
    val monthKey: String,
    val status: ExpenseStatus = ExpenseStatus.DONE,
    val isRecurring: Boolean = false,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
)
