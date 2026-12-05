package com.nopalarip.kasflow.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.nopalarip.kasflow.domain.model.CategoryIcons
import com.nopalarip.kasflow.domain.util.ColorHexUtils
import com.nopalarip.kasflow.domain.util.Validators
import com.nopalarip.kasflow.ui.components.CategoryIconMapper
import com.nopalarip.kasflow.ui.components.ConfirmDeleteDialog
import com.nopalarip.kasflow.ui.components.CustomColorPicker
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import com.nopalarip.kasflow.ui.theme.parseHexColor

private val CATEGORY_COLOR_SWATCHES = listOf(
    "#FF647C", "#4BC0C0", "#2563EB", "#10B981",
    "#F59E0B", "#EF4444", "#6366F1", "#8B5CF6",
    "#EC4899", "#14B8A6", "#F97316", "#94A3B8",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CategoryManagerSheet(
    categories: List<Category>,
    onAddCategory: (name: String, colorHex: String, iconName: String) -> Unit,
    onUpdateCategory: (id: String, name: String, colorHex: String, iconName: String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isEditingForm by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    var nameText by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var selectedColorHex by remember { mutableStateOf(CATEGORY_COLOR_SWATCHES.first()) }
    var selectedIconName by remember { mutableStateOf(CategoryIcons.DEFAULT_ICON) }
    var showCustomColorPicker by remember { mutableStateOf(false) }

    var pendingDeleteCategory by remember { mutableStateOf<Category?>(null) }

    fun openAddForm() {
        editingCategory = null
        nameText = ""
        nameError = null
        selectedColorHex = CATEGORY_COLOR_SWATCHES.first()
        selectedIconName = CategoryIcons.DEFAULT_ICON
        showCustomColorPicker = false
        isEditingForm = true
    }

    fun openEditForm(category: Category) {
        editingCategory = category
        nameText = category.name
        nameError = null
        val normalized = ColorHexUtils.normalizeHexOrNull(category.colorHex) ?: CATEGORY_COLOR_SWATCHES.first()
        selectedColorHex = normalized
        selectedIconName = category.iconName
        showCustomColorPicker = CATEGORY_COLOR_SWATCHES.none { it.equals(normalized, ignoreCase = true) }
        isEditingForm = true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FinanceShapes.sheetTop,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = FinanceTheme.colors.scrim,
    ) {
        if (isEditingForm) {
            val previewTint = parseHexColor(selectedColorHex)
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
                        text = if (editingCategory == null) "Tambah Kategori" else "Edit Kategori",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(
                        onClick = { isEditingForm = false },
                        modifier = Modifier.sizeIn(
                            minWidth = FinanceSpacing.minTouchTarget,
                            minHeight = FinanceSpacing.minTouchTarget,
                        ),
                    ) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Tutup form")
                    }
                }

                // Live preview kategori yang sedang dibuat/diedit
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = FinanceShapes.md,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        modifier = Modifier.padding(FinanceSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(FinanceShapes.sm)
                                .background(previewTint.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = CategoryIconMapper.resolve(selectedIconName),
                                contentDescription = null,
                                tint = previewTint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(FinanceSpacing.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nameText.trim().ifEmpty { "Pratinjau Kategori" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = selectedColorHex,
                                style = FinanceTheme.numbers.percentage,
                                color = FinanceTheme.colors.onSurfaceMuted,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = nameText,
                    onValueChange = {
                        nameText = it
                        nameError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nama kategori", style = MaterialTheme.typography.bodySmall) },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = FinanceShapes.lg,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )

                Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Warna",
                            style = MaterialTheme.typography.bodySmall,
                            color = FinanceTheme.colors.onSurfaceMuted,
                        )
                        FilterChip(
                            selected = showCustomColorPicker,
                            onClick = { showCustomColorPicker = !showCustomColorPicker },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = if (showCustomColorPicker) "Tutup Custom" else "Custom Warna",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            shape = FinanceShapes.pill,
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs),
                    ) {
                        CATEGORY_COLOR_SWATCHES.forEach { hex ->
                            val isSelected = selectedColorHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(hex))
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 2.5.dp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                shape = CircleShape,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clickable { selectedColorHex = hex },
                            )
                        }
                    }

                    AnimatedVisibility(visible = showCustomColorPicker) {
                        CustomColorPicker(
                            selectedHex = selectedColorHex,
                            onColorSelected = { selectedColorHex = it },
                            modifier = Modifier.padding(top = FinanceSpacing.xs),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs)) {
                    Text(
                        text = "Ikon (29 pilihan)",
                        style = MaterialTheme.typography.bodySmall,
                        color = FinanceTheme.colors.onSurfaceMuted,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs),
                    ) {
                        CategoryIcons.availableNames.forEach { iconName ->
                            val isSelected = selectedIconName == iconName
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(FinanceShapes.sm)
                                    .clickable { selectedIconName = iconName },
                                shape = FinanceShapes.sm,
                                color = if (isSelected) {
                                    previewTint.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = if (isSelected) BorderStroke(1.5.dp, previewTint) else null,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = CategoryIconMapper.resolve(iconName),
                                        contentDescription = iconName,
                                        tint = if (isSelected) previewTint else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val check = runCatching { Validators.validateCategoryName(nameText) }
                        if (check.isFailure) {
                            nameError = check.exceptionOrNull()?.message
                            return@Button
                        }
                        val validName = check.getOrThrow()
                        val validHex = ColorHexUtils.normalizeHexOrNull(selectedColorHex)
                            ?: CategoryIcons.DEFAULT_COLOR_HEX
                        val editing = editingCategory
                        if (editing == null) {
                            onAddCategory(validName, validHex, selectedIconName)
                        } else {
                            onUpdateCategory(editing.id, validName, validHex, selectedIconName)
                        }
                        isEditingForm = false
                    },
                    shape = FinanceShapes.pill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = FinanceSpacing.minTouchTarget),
                ) {
                    Text(
                        text = if (editingCategory == null) "Simpan kategori" else "Simpan perubahan",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                Spacer(modifier = Modifier.height(FinanceSpacing.sm))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Kelola Kategori",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Button(
                        onClick = ::openAddForm,
                        shape = FinanceShapes.pill,
                        contentPadding = PaddingValues(horizontal = FinanceSpacing.md),
                        modifier = Modifier.sizeIn(minHeight = FinanceSpacing.minTouchTarget),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(FinanceSpacing.xxs))
                        Text("Tambah", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(FinanceSpacing.md))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs),
                    contentPadding = PaddingValues(bottom = FinanceSpacing.md),
                ) {
                    items(categories, key = { it.id }) { cat ->
                        val tint = parseHexColor(cat.colorHex)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(FinanceShapes.md)
                                .clickable { openEditForm(cat) },
                            shape = FinanceShapes.md,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = FinanceSpacing.sm, vertical = FinanceSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(FinanceShapes.sm)
                                        .background(tint.copy(alpha = 0.14f)),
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
                                    if (cat.isDefault) {
                                        Text(
                                            text = "Bawaan (dapat diedit)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = FinanceTheme.colors.onSurfaceMuted,
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { openEditForm(cat) },
                                    modifier = Modifier.sizeIn(
                                        minWidth = FinanceSpacing.minTouchTarget,
                                        minHeight = FinanceSpacing.minTouchTarget,
                                    ),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit ${cat.name}",
                                        tint = FinanceTheme.colors.onSurfaceMuted,
                                    )
                                }

                                if (!cat.isDefault) {
                                    IconButton(
                                        onClick = { pendingDeleteCategory = cat },
                                        modifier = Modifier.sizeIn(
                                            minWidth = FinanceSpacing.minTouchTarget,
                                            minHeight = FinanceSpacing.minTouchTarget,
                                        ),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Hapus ${cat.name}",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteCategory?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Kategori",
            message = "Kategori \"${target.name}\" akan dihapus. Pengeluaran lama tetap tersimpan.",
            onConfirm = {
                onDeleteCategory(target.id)
                pendingDeleteCategory = null
            },
            onDismiss = { pendingDeleteCategory = null },
        )
    }
}
