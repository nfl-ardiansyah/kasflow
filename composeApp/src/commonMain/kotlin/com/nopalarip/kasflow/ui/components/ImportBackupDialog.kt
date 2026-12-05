package com.nopalarip.kasflow.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nopalarip.kasflow.data.backup.BackupPayload
import com.nopalarip.kasflow.data.backup.ImportMode
import com.nopalarip.kasflow.domain.util.DateUtils
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun ImportBackupDialog(
    payload: BackupPayload,
    onConfirmImport: (ImportMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val activeCategories = payload.categories.count { !it.isDeleted }
    val activeIncomes = payload.incomes.count { !it.isDeleted }
    val activeExpenses = payload.expenses.count { !it.isDeleted }
    val budgetCount = payload.budgets.size

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = FinanceShapes.lg,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Restore Backup JSON",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xs)) {
                Text(
                    text = "Backup dibuat pada ${DateUtils.formatShortDateId(payload.exportedAtEpochMs)}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
                Text(
                    text = "Isi data: $activeCategories kategori, $activeIncomes pemasukan, $activeExpenses pengeluaran, dan $budgetCount budget.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(FinanceSpacing.xs))
                Button(
                    onClick = { onConfirmImport(ImportMode.MERGE_NEWEST_WINS) },
                    shape = FinanceShapes.pill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = FinanceSpacing.minTouchTarget),
                ) {
                    Text(
                        text = "Gabungkan (Terbaru Menang)",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                OutlinedButton(
                    onClick = { onConfirmImport(ImportMode.REPLACE_ALL) },
                    shape = FinanceShapes.pill,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = FinanceSpacing.minTouchTarget),
                ) {
                    Text(
                        text = "Ganti Semua Data",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", style = MaterialTheme.typography.labelMedium)
            }
        },
    )
}
