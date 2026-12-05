package com.nopalarip.kasflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.ExpenseStatus
import com.nopalarip.kasflow.domain.util.ExpenseFilterState
import com.nopalarip.kasflow.domain.util.ExpenseSortField
import com.nopalarip.kasflow.domain.util.SortDirection
import com.nopalarip.kasflow.ui.components.CategoryIconMapper
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFilterSheet(
    currentState: ExpenseFilterState,
    categories: List<Category>,
    onApply: (ExpenseFilterState) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(currentState) { mutableStateOf(currentState) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FinanceShapes.sheetTop,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = FinanceTheme.colors.scrim,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(FinanceSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Filter & Urutkan",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                    onClick = { draft = ExpenseFilterState() },
                    modifier = Modifier.sizeIn(minHeight = FinanceSpacing.minTouchTarget),
                ) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Section 1: Status
            Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs)) {
                Text(
                    text = "Status Pengeluaran",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.xs),
                ) {
                    SelectableOptionPill(
                        label = "Semua",
                        selected = draft.status == null,
                        onClick = { draft = draft.copy(status = null) },
                        modifier = Modifier.weight(1f),
                    )
                    SelectableOptionPill(
                        label = "Lunas",
                        selected = draft.status == ExpenseStatus.DONE,
                        onClick = { draft = draft.copy(status = ExpenseStatus.DONE) },
                        modifier = Modifier.weight(1f),
                    )
                    SelectableOptionPill(
                        label = "Belum Lunas",
                        selected = draft.status == ExpenseStatus.PLANNED,
                        onClick = { draft = draft.copy(status = ExpenseStatus.PLANNED) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Section 2: Kategori Dropdown
            Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs)) {
                Text(
                    text = "Kategori",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                val selectedCategory = categories.firstOrNull { it.id == draft.categoryId }
                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "Semua kategori",
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        leadingIcon = selectedCategory?.let { cat ->
                            {
                                val tint = parseHexColor(cat.colorHex)
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(FinanceShapes.sm)
                                        .background(tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = CategoryIconMapper.resolve(cat.iconName),
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded)
                        },
                        shape = FinanceShapes.lg,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                    )

                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Semua kategori",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            },
                            onClick = {
                                draft = draft.copy(categoryId = null)
                                categoryDropdownExpanded = false
                            },
                        )
                        categories.forEach { cat ->
                            val tint = parseHexColor(cat.colorHex)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(FinanceShapes.sm)
                                            .background(tint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = CategoryIconMapper.resolve(cat.iconName),
                                            contentDescription = null,
                                            tint = tint,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                },
                                onClick = {
                                    draft = draft.copy(categoryId = cat.id)
                                    categoryDropdownExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Section 3: Sort
            Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs)) {
                Text(
                    text = "Urutkan Berdasarkan",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )

                SortCriteriaRow(
                    title = "Tanggal Ditambahkan",
                    firstLabel = "↓ Terbaru",
                    firstSelected = draft.sortField == ExpenseSortField.DATE_ADDED &&
                        draft.sortDirection == SortDirection.DESC,
                    onFirstClick = {
                        draft = draft.copy(
                            sortField = ExpenseSortField.DATE_ADDED,
                            sortDirection = SortDirection.DESC,
                        )
                    },
                    secondLabel = "↑ Terlama",
                    secondSelected = draft.sortField == ExpenseSortField.DATE_ADDED &&
                        draft.sortDirection == SortDirection.ASC,
                    onSecondClick = {
                        draft = draft.copy(
                            sortField = ExpenseSortField.DATE_ADDED,
                            sortDirection = SortDirection.ASC,
                        )
                    },
                )

                SortCriteriaRow(
                    title = "Jumlah Pengeluaran",
                    firstLabel = "↓ Terbesar",
                    firstSelected = draft.sortField == ExpenseSortField.AMOUNT &&
                        draft.sortDirection == SortDirection.DESC,
                    onFirstClick = {
                        draft = draft.copy(
                            sortField = ExpenseSortField.AMOUNT,
                            sortDirection = SortDirection.DESC,
                        )
                    },
                    secondLabel = "↑ Terkecil",
                    secondSelected = draft.sortField == ExpenseSortField.AMOUNT &&
                        draft.sortDirection == SortDirection.ASC,
                    onSecondClick = {
                        draft = draft.copy(
                            sortField = ExpenseSortField.AMOUNT,
                            sortDirection = SortDirection.ASC,
                        )
                    },
                )

                SortCriteriaRow(
                    title = "Alfabetis (Catatan)",
                    firstLabel = "↑ A–Z",
                    firstSelected = draft.sortField == ExpenseSortField.ALPHABETICAL &&
                        draft.sortDirection == SortDirection.ASC,
                    onFirstClick = {
                        draft = draft.copy(
                            sortField = ExpenseSortField.ALPHABETICAL,
                            sortDirection = SortDirection.ASC,
                        )
                    },
                    secondLabel = "↓ Z–A",
                    secondSelected = draft.sortField == ExpenseSortField.ALPHABETICAL &&
                        draft.sortDirection == SortDirection.DESC,
                    onSecondClick = {
                        draft = draft.copy(
                            sortField = ExpenseSortField.ALPHABETICAL,
                            sortDirection = SortDirection.DESC,
                        )
                    },
                )
            }

            Button(
                onClick = { onApply(draft) },
                shape = FinanceShapes.pill,
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = FinanceSpacing.minTouchTarget),
            ) {
                Text(
                    text = "Terapkan Filter",
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            Spacer(modifier = Modifier.height(FinanceSpacing.xs))
        }
    }
}

@Composable
private fun SelectableOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .sizeIn(minHeight = 40.dp)
            .clip(FinanceShapes.md)
            .clickable(onClick = onClick),
        shape = FinanceShapes.md,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            FinanceSpacing.cardBorderWidth,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = FinanceSpacing.xs, vertical = FinanceSpacing.xs),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary else FinanceTheme.colors.onSurfaceMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SortCriteriaRow(
    title: String,
    firstLabel: String,
    firstSelected: Boolean,
    onFirstClick: () -> Unit,
    secondLabel: String,
    secondSelected: Boolean,
    onSecondClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FinanceShapes.md,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(FinanceSpacing.cardBorderWidth, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FinanceSpacing.sm, vertical = FinanceSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SortDirectionChip(
                    label = firstLabel,
                    selected = firstSelected,
                    onClick = onFirstClick,
                )
                SortDirectionChip(
                    label = secondLabel,
                    selected = secondSelected,
                    onClick = onSecondClick,
                )
            }
        }
    }
}

@Composable
private fun SortDirectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .sizeIn(minHeight = 32.dp)
            .clip(FinanceShapes.sm)
            .clickable(onClick = onClick),
        shape = FinanceShapes.sm,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            FinanceSpacing.cardBorderWidth,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary else FinanceTheme.colors.onSurfaceMuted,
                maxLines = 1,
            )
        }
    }
}
