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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.nopalarip.kasflow.domain.model.Income
import com.nopalarip.kasflow.domain.model.IncomeStatus
import com.nopalarip.kasflow.domain.util.DateUtils
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.domain.util.Validators
import com.nopalarip.kasflow.ui.components.CategoryIconMapper
import com.nopalarip.kasflow.ui.components.ConfirmDeleteDialog
import com.nopalarip.kasflow.ui.components.CurrencyInputField
import com.nopalarip.kasflow.ui.components.SimpleDatePickerDialog
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor

enum class QuickAddType {
    EXPENSE,
    INCOME,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddBottomSheet(
    initialType: QuickAddType,
    initialDateEpochMs: Long,
    categories: List<Category>,
    editingIncome: Income? = null,
    editingExpense: Expense? = null,
    onDismiss: () -> Unit,
    onSaveExpense: (
        existingId: String?,
        categoryId: String,
        description: String,
        amount: Long,
        dateEpochMs: Long,
        status: ExpenseStatus,
    ) -> Unit,
    onSaveIncome: (
        existingId: String?,
        source: String,
        description: String,
        amount: Long,
        dateEpochMs: Long,
        status: IncomeStatus,
    ) -> Unit,
    onDeleteExpense: (String) -> Unit = {},
    onDeleteIncome: (String) -> Unit = {},
) {
    val isEditing = editingIncome != null || editingExpense != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember(initialType, editingIncome, editingExpense) {
        mutableStateOf(
            when {
                editingIncome != null -> QuickAddType.INCOME
                editingExpense != null -> QuickAddType.EXPENSE
                else -> initialType
            },
        )
    }

    var amountDigits by remember(editingIncome, editingExpense) {
        mutableStateOf(
            editingIncome?.amount?.toString()
                ?: editingExpense?.amount?.toString()
                ?: "",
        )
    }
    var amountError by remember { mutableStateOf<String?>(null) }

    var sourceText by remember(editingIncome) {
        mutableStateOf(editingIncome?.source.orEmpty())
    }
    var sourceError by remember { mutableStateOf<String?>(null) }

    var descriptionText by remember(editingIncome, editingExpense) {
        mutableStateOf(editingIncome?.description ?: editingExpense?.description.orEmpty())
    }
    var descriptionError by remember { mutableStateOf<String?>(null) }

    var selectedCategoryId by remember(categories, editingExpense) {
        mutableStateOf(
            editingExpense?.categoryId
                ?: categories.firstOrNull()?.id.orEmpty(),
        )
    }
    var expenseStatus by remember(editingExpense) {
        mutableStateOf(editingExpense?.status ?: ExpenseStatus.DONE)
    }
    var incomeStatus by remember(editingIncome) {
        mutableStateOf(editingIncome?.status ?: IncomeStatus.DONE)
    }
    var selectedDateEpochMs by remember(initialDateEpochMs, editingIncome, editingExpense) {
        mutableLongStateOf(
            editingIncome?.dateEpochMs
                ?: editingExpense?.dateEpochMs
                ?: initialDateEpochMs,
        )
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(FinanceSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = when {
                        editingIncome != null -> "Edit Pemasukan"
                        editingExpense != null -> "Edit Pengeluaran"
                        else -> "Tambah Transaksi"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (isEditing) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.sizeIn(
                            minWidth = FinanceSpacing.minTouchTarget,
                            minHeight = FinanceSpacing.minTouchTarget,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus transaksi",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            if (!isEditing) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = type == QuickAddType.EXPENSE,
                        onClick = {
                            type = QuickAddType.EXPENSE
                            sourceError = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) {
                        Text(text = "Pengeluaran", style = MaterialTheme.typography.labelMedium)
                    }
                    SegmentedButton(
                        selected = type == QuickAddType.INCOME,
                        onClick = {
                            type = QuickAddType.INCOME
                            sourceError = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    ) {
                        Text(text = "Pemasukan", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            CurrencyInputField(
                rawDigits = amountDigits,
                onDigitsChange = {
                    amountDigits = it
                    amountError = null
                },
                label = "Nominal",
                errorMessage = amountError,
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(FinanceShapes.lg)
                    .clickable { showDatePicker = true },
                shape = FinanceShapes.lg,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = FinanceSpacing.minTouchTarget)
                        .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Tanggal",
                            style = MaterialTheme.typography.labelMedium,
                            color = FinanceTheme.colors.onSurfaceMuted,
                        )
                        Text(
                            text = DateUtils.formatShortDateId(selectedDateEpochMs),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Pilih tanggal",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (type == QuickAddType.INCOME) {
                OutlinedTextField(
                    value = sourceText,
                    onValueChange = {
                        sourceText = it
                        sourceError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Sumber pemasukan", style = MaterialTheme.typography.bodySmall) },
                    placeholder = { Text("Mis. Gaji, Freelance", style = MaterialTheme.typography.bodySmall) },
                    isError = sourceError != null,
                    supportingText = sourceError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = FinanceShapes.lg,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            } else {
                val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }
                    ?: categories.firstOrNull()
                val selectedTint = parseHexColor(selectedCategory?.colorHex ?: "#94A3B8")

                ExposedDropdownMenuBox(
                    expanded = categoryMenuExpanded,
                    onExpandedChange = { categoryMenuExpanded = !categoryMenuExpanded },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "Pilih kategori",
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        label = { Text("Kategori", style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = selectedCategory?.let { cat ->
                            {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(FinanceShapes.sm)
                                        .background(selectedTint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = CategoryIconMapper.resolve(cat.iconName),
                                        contentDescription = null,
                                        tint = selectedTint,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded)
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
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        categories.forEach { category ->
                            val itemTint = parseHexColor(category.colorHex)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(FinanceShapes.sm)
                                            .background(itemTint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = CategoryIconMapper.resolve(category.iconName),
                                            contentDescription = null,
                                            tint = itemTint,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                },
                                onClick = {
                                    selectedCategoryId = category.id
                                    categoryMenuExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = descriptionText,
                onValueChange = {
                    descriptionText = it
                    descriptionError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Catatan (opsional)", style = MaterialTheme.typography.bodySmall) },
                placeholder = { Text("Keterangan singkat", style = MaterialTheme.typography.bodySmall) },
                isError = descriptionError != null,
                supportingText = descriptionError?.let { msg -> { Text(msg) } },
                singleLine = true,
                shape = FinanceShapes.lg,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )

            if (type == QuickAddType.INCOME) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = incomeStatus == IncomeStatus.DONE,
                        onClick = { incomeStatus = IncomeStatus.DONE },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) {
                        Text(text = "Cair", style = MaterialTheme.typography.labelMedium)
                    }
                    SegmentedButton(
                        selected = incomeStatus == IncomeStatus.PLANNED,
                        onClick = { incomeStatus = IncomeStatus.PLANNED },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    ) {
                        Text(text = "Belum Cair", style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = expenseStatus == ExpenseStatus.DONE,
                        onClick = { expenseStatus = ExpenseStatus.DONE },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) {
                        Text(text = "Lunas", style = MaterialTheme.typography.labelMedium)
                    }
                    SegmentedButton(
                        selected = expenseStatus == ExpenseStatus.PLANNED,
                        onClick = { expenseStatus = ExpenseStatus.PLANNED },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    ) {
                        Text(text = "Belum Lunas", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Button(
                onClick = {
                    val parsedAmount = RupiahFormatter.parseFormattedAmount(amountDigits) ?: 0L
                    val amountCheck = runCatching { Validators.validateAmount(parsedAmount) }
                    if (amountCheck.isFailure) {
                        amountError = amountCheck.exceptionOrNull()?.message
                        return@Button
                    }

                    val descCheck = runCatching { Validators.validateDescription(descriptionText) }
                    if (descCheck.isFailure) {
                        descriptionError = descCheck.exceptionOrNull()?.message
                        return@Button
                    }

                    if (type == QuickAddType.INCOME) {
                        val sourceCheck = runCatching { Validators.validateSource(sourceText) }
                        if (sourceCheck.isFailure) {
                            sourceError = sourceCheck.exceptionOrNull()?.message
                            return@Button
                        }
                        onSaveIncome(
                            editingIncome?.id,
                            sourceCheck.getOrThrow(),
                            descCheck.getOrThrow(),
                            amountCheck.getOrThrow(),
                            selectedDateEpochMs,
                            incomeStatus,
                        )
                    } else {
                        val categoryId = selectedCategoryId.ifBlank {
                            categories.firstOrNull()?.id.orEmpty()
                        }
                        if (categoryId.isBlank()) return@Button
                        onSaveExpense(
                            editingExpense?.id,
                            categoryId,
                            descCheck.getOrThrow(),
                            amountCheck.getOrThrow(),
                            selectedDateEpochMs,
                            expenseStatus,
                        )
                    }
                },
                shape = FinanceShapes.pill,
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = FinanceSpacing.minTouchTarget),
            ) {
                Text(
                    text = when {
                        editingIncome != null -> "Simpan perubahan"
                        editingExpense != null -> "Simpan perubahan"
                        type == QuickAddType.EXPENSE -> "Simpan pengeluaran"
                        else -> "Simpan pemasukan"
                    },
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            Spacer(modifier = Modifier.height(FinanceSpacing.sm))
        }
    }

    if (showDatePicker) {
        SimpleDatePickerDialog(
            initialDateEpochMs = selectedDateEpochMs,
            onDateSelected = { picked ->
                selectedDateEpochMs = picked
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = "Hapus Transaksi",
            message = "Transaksi ini akan dihapus dari catatan bulan ini.",
            onConfirm = {
                showDeleteConfirm = false
                editingIncome?.let { onDeleteIncome(it.id) }
                editingExpense?.let { onDeleteExpense(it.id) }
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}
