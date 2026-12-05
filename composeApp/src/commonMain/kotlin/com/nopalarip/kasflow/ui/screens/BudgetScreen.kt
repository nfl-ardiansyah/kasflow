package com.nopalarip.kasflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.model.Budget
import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.components.BudgetProgressCard
import com.nopalarip.kasflow.ui.components.CategoryIconMapper
import com.nopalarip.kasflow.ui.components.EmptyStateCard
import com.nopalarip.kasflow.ui.components.FinanceCard
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor

@Composable
fun BudgetScreen(
    budgets: List<Budget>,
    expenses: List<Expense>,
    categories: List<Category>,
    onEditBudget: (Category) -> Unit,
    onOpenCategoryManager: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val budgetMap = remember(budgets) { budgets.associateBy { it.categoryId } }
    val spentByCategory = remember(expenses) {
        expenses.groupBy { it.categoryId }.mapValues { (_, list) -> list.sumOf { it.amount } }
    }

    val budgetedCategories = remember(categories, budgetMap) {
        categories.filter { budgetMap.containsKey(it.id) }
    }
    val unbudgetedCategories = remember(categories, budgetMap) {
        categories.filter { !budgetMap.containsKey(it.id) }
    }

    val totalLimit = remember(budgets) { budgets.sumOf { it.limitAmount } }
    val totalSpentInBudgeted = remember(budgetedCategories, spentByCategory) {
        budgetedCategories.sumOf { spentByCategory[it.id] ?: 0L }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = FinanceSpacing.md,
            end = FinanceSpacing.md,
            top = FinanceSpacing.sm,
            bottom = FinanceSpacing.listBottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(FinanceSpacing.sm),
    ) {
        item(key = "budget_overview") {
            FinanceCard(modifier = Modifier.fillMaxWidth(), shape = FinanceShapes.xl) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total Anggaran Bulan Ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = FinanceTheme.colors.onSurfaceMuted,
                    )
                    OutlinedButton(
                        onClick = onOpenCategoryManager,
                        shape = FinanceShapes.pill,
                        contentPadding = PaddingValues(horizontal = FinanceSpacing.sm),
                        modifier = Modifier.sizeIn(minHeight = 36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Category,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(FinanceSpacing.xxs))
                        Text("Kategori", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(FinanceSpacing.xs))

                Text(
                    text = RupiahFormatter.formatRupiah(totalLimit),
                    style = FinanceTheme.numbers.amountHero,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(FinanceSpacing.md))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(FinanceSpacing.sm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Terpakai (kategori berbudget)",
                        style = MaterialTheme.typography.bodySmall,
                        color = FinanceTheme.colors.onSurfaceMuted,
                    )
                    Text(
                        text = RupiahFormatter.formatRupiah(totalSpentInBudgeted),
                        style = FinanceTheme.numbers.amountRow,
                        color = if (totalLimit > 0L && totalSpentInBudgeted > totalLimit) {
                            FinanceTheme.colors.budgetOver
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }

        if (budgetedCategories.isEmpty()) {
            item(key = "budget_empty") {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "Budget bulan ini belum diatur.",
                    subtitle = "Pilih kategori di bawah ini untuk menetapkan batas pengeluaran bulanan.",
                )
            }
        } else {
            item(key = "budgeted_header") {
                Text(
                    text = "Anggaran Aktif (ketuk untuk ubah)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            items(budgetedCategories, key = { "b_${it.id}" }) { cat ->
                val budget = budgetMap[cat.id] ?: return@items
                val spent = spentByCategory[cat.id] ?: 0L
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FinanceShapes.lg)
                        .clickable { onEditBudget(cat) },
                ) {
                    BudgetProgressCard(
                        categoryName = cat.name,
                        icon = CategoryIconMapper.resolve(cat.iconName),
                        categoryTint = parseHexColor(cat.colorHex),
                        spentAmount = spent,
                        limitAmount = budget.limitAmount,
                    )
                }
            }
        }

        if (unbudgetedCategories.isNotEmpty()) {
            item(key = "unbudgeted_header") {
                Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                Text(
                    text = "Belum Diatur",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            items(unbudgetedCategories, key = { "u_${it.id}" }) { cat ->
                val tint = parseHexColor(cat.colorHex)
                val spent = spentByCategory[cat.id] ?: 0L
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FinanceShapes.md)
                        .clickable { onEditBudget(cat) },
                    shape = FinanceShapes.md,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = FinanceSpacing.minTouchTarget)
                            .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(FinanceShapes.sm)
                                .background(tint.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = CategoryIconMapper.resolve(cat.iconName),
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(FinanceSpacing.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (spent > 0L) {
                                Text(
                                    text = "Terpakai ${RupiahFormatter.formatRupiah(spent)}",
                                    style = FinanceTheme.numbers.percentage,
                                    color = FinanceTheme.colors.onSurfaceMuted,
                                )
                            }
                        }
                        Text(
                            text = "Atur Budget",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
