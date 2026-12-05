package com.nopalarip.kasflow.domain.util

/**
 * Validator nominal dan field teks yang parity dengan `remaster/src/utils/validators.js`
 * serta batasan panjang skema di `mobile/PLAN.md`.
 */
object Validators {
    const val MAX_AMOUNT: Long = 1_000_000_000_000L
    const val MAX_CATEGORY_NAME_LENGTH: Int = 50
    const val MAX_SOURCE_LENGTH: Int = 100
    const val MAX_DESCRIPTION_LENGTH: Int = 255

    fun validateAmount(amount: Long): Long {
        require(amount > 0L) { "Nominal harus berupa angka valid lebih dari 0." }
        require(amount <= MAX_AMOUNT) { "Nominal melebihi batas maksimum." }
        return amount
    }

    fun validateBudgetAmount(amount: Long): Long {
        require(amount >= 0L) { "Nominal budget harus berupa angka valid (>= 0)." }
        require(amount <= MAX_AMOUNT) { "Nominal budget melebihi batas maksimum." }
        return amount
    }

    fun validateCategoryName(name: String): String {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Nama kategori wajib diisi." }
        require(trimmed.length <= MAX_CATEGORY_NAME_LENGTH) {
            "Nama kategori maksimal $MAX_CATEGORY_NAME_LENGTH karakter."
        }
        return trimmed
    }

    fun validateSource(source: String): String {
        val trimmed = source.trim()
        require(trimmed.isNotEmpty()) { "Sumber pemasukan wajib diisi." }
        require(trimmed.length <= MAX_SOURCE_LENGTH) {
            "Sumber pemasukan maksimal $MAX_SOURCE_LENGTH karakter."
        }
        return trimmed
    }

    fun validateDescription(description: String): String {
        val trimmed = description.trim()
        require(trimmed.length <= MAX_DESCRIPTION_LENGTH) {
            "Deskripsi maksimal $MAX_DESCRIPTION_LENGTH karakter."
        }
        return trimmed
    }

    fun validateMonthKey(monthKey: String): String {
        val regex = Regex("""^\d{4}-(0[1-9]|1[0-2])$""")
        require(regex.matches(monthKey)) { "Format bulan harus YYYY-MM." }
        return monthKey
    }
}
