package com.nopalarip.kasflow.domain.model

enum class IncomeStatus(val rawValue: String) {
    DONE("DONE"),
    PLANNED("PLANNED");

    companion object {
        fun fromRaw(raw: String?): IncomeStatus {
            return when (raw?.trim()?.uppercase()) {
                "PLANNED", "PENDING", "UNPAID", "BELUM_CAIR" -> PLANNED
                else -> DONE
            }
        }
    }
}

data class Income(
    val id: String,
    val source: String,
    val description: String,
    val amount: Long,
    val dateEpochMs: Long,
    val monthKey: String,
    val status: IncomeStatus = IncomeStatus.DONE,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
)
