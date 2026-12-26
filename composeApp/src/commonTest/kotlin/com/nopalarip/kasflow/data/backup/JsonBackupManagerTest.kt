package com.nopalarip.kasflow.data.backup

import com.nopalarip.kasflow.data.local.entity.BudgetEntity
import com.nopalarip.kasflow.data.local.entity.CategoryEntity
import com.nopalarip.kasflow.data.local.entity.ExpenseEntity
import com.nopalarip.kasflow.data.local.entity.IncomeEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class JsonBackupManagerTest {

    private val manager = JsonBackupManager()

    @Test
    fun encodeAndDecode_roundTripsSchemaV1Payload() {
        val payload = BackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = 1_796_280_000_000L,
            categories = listOf(
                CategoryBackupDto(
                    id = "kebutuhan-dapur",
                    name = "Kebutuhan Dapur",
                    colorHex = "#FF647C",
                    iconName = "ShoppingBag",
                    isDefault = true,
                    updatedAtEpochMs = 100L,
                ),
            ),
            incomes = listOf(
                IncomeBackupDto(
                    id = "inc-1",
                    source = "Gaji",
                    description = "Bulanan",
                    amount = 5_000_000L,
                    dateEpochMs = 1_796_200_000_000L,
                    monthKey = "2026-12",
                    updatedAtEpochMs = 200L,
                ),
            ),
            expenses = listOf(
                ExpenseBackupDto(
                    id = "exp-1",
                    categoryId = "kebutuhan-dapur",
                    description = "Belanja",
                    amount = 150_000L,
                    dateEpochMs = 1_796_210_000_000L,
                    monthKey = "2026-12",
                    status = "DONE",
                    updatedAtEpochMs = 300L,
                ),
            ),
            budgets = listOf(
                BudgetBackupDto(
                    categoryId = "kebutuhan-dapur",
                    monthKey = "2026-12",
                    limitAmount = 2_000_000L,
                    updatedAtEpochMs = 400L,
                ),
            ),
        )

        val jsonStr = manager.encode(payload)
        assertTrue(jsonStr.contains("\"schemaVersion\": 1"))
        val decoded = manager.decode(jsonStr)
        assertEquals(payload, decoded)
    }

    @Test
    fun decode_rejectsUnsupportedSchemaVersion() {
        val badJson = """
            {
              "schemaVersion": 99,
              "exportedAtEpochMs": 1796280000000,
              "categories": [],
              "incomes": [],
              "expenses": [],
              "budgets": []
            }
        """.trimIndent()

        assertFailsWith<IllegalArgumentException> {
            manager.decode(badJson)
        }
    }

    @Test
    fun mergeNewestWins_prefersHigherUpdatedAtEpochMs() {
        val localCats = listOf(
            CategoryEntity("c1", "Lama", "#111111", "Coffee", isDefault = false, updatedAtEpochMs = 500L),
            CategoryEntity("c2", "Tetap Lokal", "#222222", "Tag", isDefault = false, updatedAtEpochMs = 900L),
        )
        val localIncomes = listOf(
            IncomeEntity("i1", "Gaji", "", 5_000_000L, 1000L, "2026-12", updatedAtEpochMs = 100L),
        )
        val localExpenses = listOf(
            ExpenseEntity("e1", "c1", "Kopi Lokal", 25_000L, 1000L, "2026-12", "DONE", false, updatedAtEpochMs = 800L),
        )
        val localBudgets = listOf(
            BudgetEntity("c1", "2026-12", 1_000_000L, updatedAtEpochMs = 200L),
        )

        val incoming = BackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = 2000L,
            categories = listOf(
                CategoryBackupDto("c1", "Baru", "#333333", "Home", isDefault = false, updatedAtEpochMs = 700L),
                CategoryBackupDto("c2", "Kalah Lama", "#444444", "Car", isDefault = false, updatedAtEpochMs = 300L),
            ),
            incomes = listOf(
                IncomeBackupDto("i1", "Gaji Naik", "", 6_000_000L, 1000L, "2026-12", updatedAtEpochMs = 500L),
            ),
            expenses = listOf(
                ExpenseBackupDto("e1", "c1", "Kopi Lama", 20_000L, 1000L, "2026-12", "PLANNED", false, updatedAtEpochMs = 400L),
            ),
            budgets = listOf(
                BudgetBackupDto("c1", "2026-12", 1_500_000L, updatedAtEpochMs = 200L),
            ),
        )

        val merged = manager.mergeNewestWins(
            localCategories = localCats,
            localIncomes = localIncomes,
            localExpenses = localExpenses,
            localBudgets = localBudgets,
            incoming = incoming,
        )

        assertEquals("Baru", merged.categories.first { it.id == "c1" }.name)
        assertEquals("Tetap Lokal", merged.categories.first { it.id == "c2" }.name)
        assertEquals(6_000_000L, merged.incomes.first { it.id == "i1" }.amount)
        assertEquals("Kopi Lokal", merged.expenses.first { it.id == "e1" }.description)
        assertEquals(1_500_000L, merged.budgets.first().limitAmount)
    }

    @Test
    fun decode_preservesDecemberMonthKeyWhenDateEpochIsInAugust() {
        val aug15EpochMs = 1_786_788_000_000L
        val payload = BackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = aug15EpochMs,
            incomes = listOf(
                IncomeBackupDto(
                    id = "inc-dec-from-aug",
                    source = "Bonus Akhir Tahun",
                    amount = 3_000_000L,
                    dateEpochMs = aug15EpochMs,
                    monthKey = "2026-12",
                    updatedAtEpochMs = aug15EpochMs,
                ),
            ),
            expenses = listOf(
                ExpenseBackupDto(
                    id = "exp-dec-from-aug",
                    categoryId = "kebutuhan-dapur",
                    description = "Rencana Desember",
                    amount = 500_000L,
                    dateEpochMs = aug15EpochMs,
                    monthKey = "2026-12",
                    status = "PLANNED",
                    updatedAtEpochMs = aug15EpochMs,
                ),
            ),
        )

        val decoded = manager.decode(manager.encode(payload))
        assertEquals("2026-12", decoded.incomes.single().toEntity().monthKey)
        assertEquals("2026-12", decoded.expenses.single().toEntity().monthKey)
    }

    @Test
    fun decode_defaultsLegacyIncomeWithoutStatusToDone_andPreservesPlanned() {
        val legacyJson = """
            {
              "schemaVersion": 1,
              "exportedAtEpochMs": 1796280000000,
              "categories": [],
              "incomes": [
                {
                  "id": "inc-legacy",
                  "source": "Gaji Lama",
                  "description": "",
                  "amount": 5000000,
                  "dateEpochMs": 1796200000000,
                  "monthKey": "2026-12",
                  "updatedAtEpochMs": 1796200000000
                },
                {
                  "id": "inc-planned",
                  "source": "Bonus Akhir Tahun",
                  "description": "Menunggu cair",
                  "amount": 2000000,
                  "dateEpochMs": 1796210000000,
                  "monthKey": "2026-12",
                  "status": "PLANNED",
                  "updatedAtEpochMs": 1796210000000
                }
              ],
              "expenses": [],
              "budgets": []
            }
        """.trimIndent()

        val decoded = manager.decode(legacyJson)
        assertEquals("DONE", decoded.incomes.first { it.id == "inc-legacy" }.toEntity().status)
        assertEquals("PLANNED", decoded.incomes.first { it.id == "inc-planned" }.toEntity().status)
    }
}
