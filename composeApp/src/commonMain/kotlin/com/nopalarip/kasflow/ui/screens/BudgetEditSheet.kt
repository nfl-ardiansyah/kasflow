package com.nopalarip.kasflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.domain.util.Validators
import com.nopalarip.kasflow.ui.components.CurrencyInputField
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetEditSheet(
    category: Category,
    monthLabel: String,
    currentLimit: Long?,
    onSaveLimit: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var digits by remember(category.id, currentLimit) {
        mutableStateOf(if (currentLimit != null && currentLimit > 0L) currentLimit.toString() else "")
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                .padding(horizontal = FinanceSpacing.md, vertical = FinanceSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(FinanceSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Atur Budget: ${category.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = FinanceTheme.colors.onSurfaceMuted,
                    )
                }

                if (currentLimit != null && currentLimit > 0L) {
                    TextButton(
                        onClick = { onSaveLimit(0L) },
                        modifier = Modifier.sizeIn(minHeight = FinanceSpacing.minTouchTarget),
                    ) {
                        Text(
                            text = "Reset Budget",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            CurrencyInputField(
                rawDigits = digits,
                onDigitsChange = {
                    digits = it
                    errorMessage = null
                },
                label = "Batas anggaran (0 untuk hapus)",
                errorMessage = errorMessage,
            )

            Button(
                onClick = {
                    val parsed = RupiahFormatter.parseFormattedAmount(digits) ?: 0L
                    val check = runCatching { Validators.validateBudgetAmount(parsed) }
                    if (check.isFailure) {
                        errorMessage = check.exceptionOrNull()?.message
                        return@Button
                    }
                    onSaveLimit(check.getOrThrow())
                },
                shape = FinanceShapes.pill,
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = FinanceSpacing.minTouchTarget),
            ) {
                Text(text = "Simpan budget", style = MaterialTheme.typography.labelMedium)
            }

            Spacer(modifier = Modifier.height(FinanceSpacing.sm))
        }
    }
}
