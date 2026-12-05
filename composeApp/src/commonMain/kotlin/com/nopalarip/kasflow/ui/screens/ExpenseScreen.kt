package com.nopalarip.kasflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.ExpenseStatus
import com.nopalarip.kasflow.domain.util.DateUtils
import com.nopalarip.kasflow.domain.util.ExpenseFilterSort
import com.nopalarip.kasflow.domain.util.ExpenseFilterState
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.components.CategoryIconMapper
import com.nopalarip.kasflow.ui.components.EmptyStateCard
import com.nopalarip.kasflow.ui.components.FinanceCard
import com.nopalarip.kasflow.ui.components.TransactionRow
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor

@Composable
fun ExpenseScreen(
    expenses: List<Expense>,
    categories: List<Category>,
    onToggleExpenseStatus: (String) -> Unit,
    onEditExpense: (Expense) -> Unit,
    onOpenQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterState by remember { mutableStateOf(ExpenseFilterState()) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }

    val filteredExpenses = remember(expenses, categories, searchQuery, filterState) {
        ExpenseFilterSort.apply(
            expenses = expenses,
            categories = categories,
            searchQuery = searchQuery,
            state = filterState,
        )
    }

    val totalExpense = remember(expenses) { expenses.sumOf { it.amount } }
    val doneExpense = remember(expenses) {
        expenses.filter { it.status == ExpenseStatus.DONE }.sumOf { it.amount }
    }
    val plannedExpense = remember(expenses) {
        expenses.filter { it.status == ExpenseStatus.PLANNED }.sumOf { it.amount }
    }
    val plannedCount = remember(expenses) {
        expenses.count { it.status == ExpenseStatus.PLANNED }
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
        item(key = "expense_summary") {
            FinanceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = FinanceShapes.xl,
                contentPadding = PaddingValues(FinanceSpacing.lg),
            ) {
                Text(
                    text = "Pengeluaran Aktual (Lunas)",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                Text(
                    text = RupiahFormatter.formatRupiah(doneExpense),
                    style = FinanceTheme.numbers.amountHero,
                    color = FinanceTheme.colors.expense,
                )

                Spacer(modifier = Modifier.height(FinanceSpacing.md))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(FinanceSpacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.md),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Perkiraan Total",
                            style = MaterialTheme.typography.bodySmall,
                            color = FinanceTheme.colors.onSurfaceMuted,
                        )
                        Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                        Text(
                            text = RupiahFormatter.formatRupiah(totalExpense),
                            style = FinanceTheme.numbers.amountCard,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Belum Lunas ($plannedCount item)",
                            style = MaterialTheme.typography.bodySmall,
                            color = FinanceTheme.colors.onSurfaceMuted,
                        )
                        Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                        Text(
                            text = RupiahFormatter.formatRupiah(plannedExpense),
                            style = FinanceTheme.numbers.amountCard,
                            color = FinanceTheme.colors.planned,
                        )
                    }
                }
            }
        }

        if (expenses.isNotEmpty()) {
            item(key = "expense_search_and_filter") {
                val activeCount = filterState.activeCount
                val hasActive = activeCount > 0

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.xs),
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "Cari catatan atau kategori...",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = FinanceTheme.colors.onSurfaceMuted,
                            )
                        },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Bersihkan pencarian",
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        singleLine = true,
                        shape = FinanceShapes.lg,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                    )

                    Surface(
                        modifier = Modifier
                            .height(56.dp)
                            .sizeIn(minWidth = FinanceSpacing.minTouchTarget)
                            .clip(FinanceShapes.lg)
                            .clickable { showFilterSheet = true },
                        shape = FinanceShapes.lg,
                        color = if (hasActive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            FinanceSpacing.cardBorderWidth,
                            if (hasActive) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = FinanceSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Filter dan urutkan",
                                tint = if (hasActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    FinanceTheme.colors.onSurfaceMuted
                                },
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (hasActive) "Filter ($activeCount)" else "Filter",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hasActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
        }

        if (filteredExpenses.isEmpty()) {
            item(key = "expense_empty") {
                if (expenses.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.ArrowUpward,
                        title = "Belum ada pengeluaran di bulan ini.",
                        subtitle = "Catat belanja atau tagihan agar kondisi budget selalu terpantau.",
                        ctaLabel = "Tambah Pengeluaran",
                        onCtaClick = onOpenQuickAdd,
                    )
                } else {
                    EmptyStateCard(
                        icon = Icons.Rounded.Search,
                        title = "Tidak ada pengeluaran yang cocok.",
                        subtitle = "Ubah filter status, kategori, atau kata kunci pencarian.",
                        ctaLabel = "Reset filter",
                        onCtaClick = {
                            searchQuery = ""
                            filterState = ExpenseFilterState()
                        },
                    )
                }
            }
        } else {
            items(filteredExpenses, key = { it.id }) { exp ->
                val cat = categoryMap[exp.categoryId]
                TransactionRow(
                    title = exp.description.ifBlank { cat?.name ?: "Pengeluaran" },
                    subtitle = cat?.name ?: "Kategori",
                    dateText = DateUtils.formatShortDateId(exp.dateEpochMs),
                    amount = exp.amount,
                    isIncome = false,
                    icon = CategoryIconMapper.resolve(cat?.iconName ?: "Coffee"),
                    tintColor = parseHexColor(cat?.colorHex ?: "#94A3B8"),
                    status = exp.status,
                    onToggleStatus = { onToggleExpenseStatus(exp.id) },
                    onClick = { onEditExpense(exp) },
                )
            }
        }
    }

    if (showFilterSheet) {
        ExpenseFilterSheet(
            currentState = filterState,
            categories = categories,
            onApply = { next ->
                filterState = next
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false },
        )
    }
}
