package com.nopalarip.kasflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.nopalarip.kasflow.domain.model.Income
import com.nopalarip.kasflow.domain.util.DateUtils
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.components.EmptyStateCard
import com.nopalarip.kasflow.ui.components.FinanceCard
import com.nopalarip.kasflow.ui.components.TransactionRow
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun IncomeScreen(
    incomes: List<Income>,
    onEditIncome: (Income) -> Unit,
    onOpenQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredIncomes = remember(incomes, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            incomes
        } else {
            incomes.filter {
                it.source.contains(q, ignoreCase = true) ||
                    it.description.contains(q, ignoreCase = true)
            }
        }
    }
    val allMonthIncome = remember(incomes) { incomes.sumOf { it.amount } }
    val filteredTotal = remember(filteredIncomes) { filteredIncomes.sumOf { it.amount } }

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
        item(key = "income_summary") {
            FinanceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = FinanceShapes.xl,
                contentPadding = PaddingValues(FinanceSpacing.lg),
            ) {
                Text(
                    text = if (searchQuery.isBlank()) "Pemasukan Aktual" else "Total Hasil Filter",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                Text(
                    text = RupiahFormatter.formatRupiah(filteredTotal),
                    style = FinanceTheme.numbers.amountHero,
                    color = FinanceTheme.colors.income,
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
                            text = "Perkiraan Pemasukan",
                            style = MaterialTheme.typography.bodySmall,
                            color = FinanceTheme.colors.onSurfaceMuted,
                        )
                        Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                        Text(
                            text = RupiahFormatter.formatRupiah(allMonthIncome),
                            style = FinanceTheme.numbers.amountCard,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Jumlah Transaksi",
                            style = MaterialTheme.typography.bodySmall,
                            color = FinanceTheme.colors.onSurfaceMuted,
                        )
                        Spacer(modifier = Modifier.height(FinanceSpacing.xxs))
                        Text(
                            text = "${filteredIncomes.size} item",
                            style = FinanceTheme.numbers.amountCard,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        if (incomes.isNotEmpty()) {
            item(key = "income_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Cari sumber atau catatan...",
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
            }
        }

        if (filteredIncomes.isEmpty()) {
            item(key = "income_empty") {
                if (incomes.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.ArrowDownward,
                        title = "Belum ada pemasukan di bulan ini.",
                        subtitle = "Tambahkan gaji, bonus, atau pemasukan lainnya.",
                        ctaLabel = "Tambah Pemasukan",
                        onCtaClick = onOpenQuickAdd,
                    )
                } else {
                    EmptyStateCard(
                        icon = Icons.Rounded.Search,
                        title = "Tidak ada pemasukan yang cocok.",
                        subtitle = "Coba kata kunci lain atau bersihkan pencarian.",
                        ctaLabel = "Reset pencarian",
                        onCtaClick = { searchQuery = "" },
                    )
                }
            }
        } else {
            items(filteredIncomes, key = { it.id }) { inc ->
                TransactionRow(
                    title = inc.source,
                    subtitle = inc.description,
                    dateText = DateUtils.formatShortDateId(inc.dateEpochMs),
                    amount = inc.amount,
                    isIncome = true,
                    icon = Icons.Rounded.Work,
                    tintColor = FinanceTheme.colors.income,
                    onClick = { onEditIncome(inc) },
                )
            }
        }
    }
}
