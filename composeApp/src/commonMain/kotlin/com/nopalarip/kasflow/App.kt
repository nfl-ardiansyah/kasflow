package com.nopalarip.kasflow

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nopalarip.kasflow.data.backup.BackupPayload
import com.nopalarip.kasflow.data.prefs.ThemePrefsStorage
import com.nopalarip.kasflow.data.repository.FinanceRepository
import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.Income
import com.nopalarip.kasflow.domain.util.DateUtils
import com.nopalarip.kasflow.ui.components.ImportBackupDialog
import com.nopalarip.kasflow.ui.components.MonthSelectorTopBar
import com.nopalarip.kasflow.ui.navigation.AppDestination
import com.nopalarip.kasflow.ui.platform.rememberBackupFilePicker
import com.nopalarip.kasflow.ui.screens.BudgetEditSheet
import com.nopalarip.kasflow.ui.screens.BudgetScreen
import com.nopalarip.kasflow.ui.screens.CategoryManagerSheet
import com.nopalarip.kasflow.ui.screens.DashboardScreen
import com.nopalarip.kasflow.ui.screens.ExpenseScreen
import com.nopalarip.kasflow.ui.screens.IncomeScreen
import com.nopalarip.kasflow.ui.screens.QuickAddBottomSheet
import com.nopalarip.kasflow.ui.screens.QuickAddType
import com.nopalarip.kasflow.ui.screens.ReportsScreen
import com.nopalarip.kasflow.ui.screens.SettingsSheet
import com.nopalarip.kasflow.ui.theme.FinanceDashboardTheme
import com.nopalarip.kasflow.ui.theme.FinanceTheme
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.koin.compose.koinInject

@Composable
fun App(
    repository: FinanceRepository = koinInject(),
    themePrefsStorage: ThemePrefsStorage = koinInject(),
) {
    val themePrefs by themePrefsStorage.preferences.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        repository.ensureSeeded()
    }

    var currentDestination by remember { mutableStateOf(AppDestination.DASHBOARD) }
    var selectedMonthKey by remember { mutableStateOf(DateUtils.currentMonthKey()) }
    var selectedYear by remember {
        mutableIntStateOf(selectedMonthKey.substringBefore("-").toIntOrNull() ?: 2026)
    }

    var showQuickAdd by remember { mutableStateOf(false) }
    var editingIncome by remember { mutableStateOf<Income?>(null) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var editingBudgetCategory by remember { mutableStateOf<Category?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var pendingImportBackup by remember { mutableStateOf<Pair<String, BackupPayload>?>(null) }

    val backupPicker = rememberBackupFilePicker(
        onExportTargetReady = { writeJson ->
            coroutineScope.launch {
                runCatching {
                    val json = repository.exportBackupJson()
                    writeJson(json).getOrThrow()
                }.onSuccess {
                    showSettings = false
                    snackbarHostState.showSnackbar("Backup JSON berhasil disimpan")
                }.onFailure { err ->
                    snackbarHostState.showSnackbar(err.message ?: "Gagal mengekspor backup JSON")
                }
            }
        },
        onImportContentLoaded = { contentResult ->
            coroutineScope.launch {
                contentResult.mapCatching { rawJson ->
                    rawJson to repository.previewBackup(rawJson)
                }.onSuccess { preview ->
                    showSettings = false
                    pendingImportBackup = preview
                }.onFailure { err ->
                    snackbarHostState.showSnackbar(err.message ?: "File backup JSON tidak valid")
                }
            }
        },
    )

    val categories by repository.observeCategories().collectAsState(initial = emptyList())
    val incomes by repository.observeIncomes(selectedMonthKey).collectAsState(initial = emptyList())
    val expenses by repository.observeExpenses(selectedMonthKey).collectAsState(initial = emptyList())
    val budgets by repository.observeBudgets(selectedMonthKey).collectAsState(initial = emptyList())
    val yearlyIncomes by repository.observeIncomesByYear(selectedYear).collectAsState(initial = emptyList())
    val yearlyExpenses by repository.observeExpensesByYear(selectedYear).collectAsState(initial = emptyList())

    fun closeTransactionSheet() {
        showQuickAdd = false
        editingIncome = null
        editingExpense = null
    }

    FinanceDashboardTheme(themePreferences = themePrefs) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                MonthSelectorTopBar(
                    monthLabel = DateUtils.formatShortMonthLabelId(selectedMonthKey),
                    showMonthSelector = currentDestination.supportsMonthSelector,
                    onPrevMonth = {
                        selectedMonthKey = DateUtils.shiftMonthKey(selectedMonthKey, -1)
                    },
                    onNextMonth = {
                        selectedMonthKey = DateUtils.shiftMonthKey(selectedMonthKey, 1)
                    },
                    onOpenSettings = { showSettings = true },
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    AppDestination.entries.forEach { destination ->
                        val selected = currentDestination == destination
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentDestination = destination },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                )
                            },
                            label = {
                                Text(
                                    text = destination.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = FinanceTheme.colors.onSurfaceMuted,
                                unselectedTextColor = FinanceTheme.colors.onSurfaceMuted,
                            ),
                        )
                    }
                }
            },
            floatingActionButton = {
                if (currentDestination.supportsQuickAdd) {
                    FloatingActionButton(
                        onClick = {
                            editingIncome = null
                            editingExpense = null
                            showQuickAdd = true
                        },
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah Transaksi",
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                val toggleIncome: (String) -> Unit = { id ->
                    coroutineScope.launch { repository.toggleIncomeStatus(id) }
                }
                val toggleExpense: (String) -> Unit = { id ->
                    coroutineScope.launch { repository.toggleExpenseStatus(id) }
                }
                Crossfade(
                    targetState = currentDestination,
                    animationSpec = tween(durationMillis = 200),
                ) { destination ->
                    when (destination) {
                        AppDestination.DASHBOARD -> DashboardScreen(
                            incomes = incomes,
                            expenses = expenses,
                            categories = categories,
                            onToggleIncomeStatus = toggleIncome,
                            onToggleExpenseStatus = toggleExpense,
                            onEditIncome = { editingIncome = it },
                            onEditExpense = { editingExpense = it },
                            onOpenQuickAdd = { showQuickAdd = true },
                        )

                        AppDestination.INCOME -> IncomeScreen(
                            incomes = incomes,
                            onToggleIncomeStatus = toggleIncome,
                            onEditIncome = { editingIncome = it },
                            onOpenQuickAdd = { showQuickAdd = true },
                        )

                        AppDestination.EXPENSE -> ExpenseScreen(
                            expenses = expenses,
                            categories = categories,
                            onToggleExpenseStatus = toggleExpense,
                            onEditExpense = { editingExpense = it },
                            onOpenQuickAdd = { showQuickAdd = true },
                        )

                        AppDestination.BUDGET -> BudgetScreen(
                            budgets = budgets,
                            expenses = expenses,
                            categories = categories,
                            onEditBudget = { editingBudgetCategory = it },
                            onOpenCategoryManager = { showCategoryManager = true },
                        )

                        AppDestination.REPORTS -> ReportsScreen(
                            selectedYear = selectedYear,
                            onPrevYear = { selectedYear -= 1 },
                            onNextYear = { selectedYear += 1 },
                            yearlyIncomes = yearlyIncomes,
                            yearlyExpenses = yearlyExpenses,
                            categories = categories,
                        )
                    }
                }
            }
        }

        if (showQuickAdd || editingIncome != null || editingExpense != null) {
            val initialType = if (currentDestination == AppDestination.INCOME) {
                QuickAddType.INCOME
            } else {
                QuickAddType.EXPENSE
            }
            QuickAddBottomSheet(
                initialType = initialType,
                initialDateEpochMs = defaultEpochForMonth(selectedMonthKey),
                categories = categories,
                editingIncome = editingIncome,
                editingExpense = editingExpense,
                onDismiss = ::closeTransactionSheet,
                onSaveExpense = { existingId, categoryId, description, amount, dateEpochMs, status ->
                    coroutineScope.launch {
                        runCatching {
                            if (existingId == null) {
                                repository.addExpense(
                                    categoryId = categoryId,
                                    description = description,
                                    amount = amount,
                                    dateEpochMs = dateEpochMs,
                                    status = status,
                                    targetMonthKey = selectedMonthKey,
                                )
                            } else {
                                repository.updateExpense(
                                    id = existingId,
                                    categoryId = categoryId,
                                    description = description,
                                    amount = amount,
                                    dateEpochMs = dateEpochMs,
                                    status = status,
                                    targetMonthKey = selectedMonthKey,
                                )
                            }
                        }.onSuccess {
                            closeTransactionSheet()
                            snackbarHostState.showSnackbar(
                                if (existingId == null) "Pengeluaran disimpan" else "Pengeluaran diperbarui",
                            )
                        }.onFailure { err ->
                            snackbarHostState.showSnackbar(err.message ?: "Gagal menyimpan pengeluaran")
                        }
                    }
                },
                onSaveIncome = { existingId, source, description, amount, dateEpochMs, status ->
                    coroutineScope.launch {
                        runCatching {
                            if (existingId == null) {
                                repository.addIncome(
                                    source = source,
                                    description = description,
                                    amount = amount,
                                    dateEpochMs = dateEpochMs,
                                    status = status,
                                    targetMonthKey = selectedMonthKey,
                                )
                            } else {
                                repository.updateIncome(
                                    id = existingId,
                                    source = source,
                                    description = description,
                                    amount = amount,
                                    dateEpochMs = dateEpochMs,
                                    status = status,
                                    targetMonthKey = selectedMonthKey,
                                )
                            }
                        }.onSuccess {
                            closeTransactionSheet()
                            snackbarHostState.showSnackbar(
                                if (existingId == null) "Pemasukan disimpan" else "Pemasukan diperbarui",
                            )
                        }.onFailure { err ->
                            snackbarHostState.showSnackbar(err.message ?: "Gagal menyimpan pemasukan")
                        }
                    }
                },
                onDeleteExpense = { id ->
                    coroutineScope.launch {
                        runCatching { repository.deleteExpense(id) }
                            .onSuccess {
                                closeTransactionSheet()
                                snackbarHostState.showSnackbar("Pengeluaran dihapus")
                            }
                            .onFailure { err ->
                                snackbarHostState.showSnackbar(err.message ?: "Gagal menghapus pengeluaran")
                            }
                    }
                },
                onDeleteIncome = { id ->
                    coroutineScope.launch {
                        runCatching { repository.deleteIncome(id) }
                            .onSuccess {
                                closeTransactionSheet()
                                snackbarHostState.showSnackbar("Pemasukan dihapus")
                            }
                            .onFailure { err ->
                                snackbarHostState.showSnackbar(err.message ?: "Gagal menghapus pemasukan")
                            }
                    }
                },
            )
        }

        editingBudgetCategory?.let { targetCategory ->
            val currentBudget = budgets.firstOrNull { it.categoryId == targetCategory.id }
            BudgetEditSheet(
                category = targetCategory,
                monthLabel = DateUtils.formatMonthLabelId(selectedMonthKey),
                currentLimit = currentBudget?.limitAmount,
                onSaveLimit = { limitAmount ->
                    coroutineScope.launch {
                        runCatching {
                            repository.setBudget(
                                categoryId = targetCategory.id,
                                monthKey = selectedMonthKey,
                                limitAmount = limitAmount,
                            )
                        }.onSuccess {
                            editingBudgetCategory = null
                            snackbarHostState.showSnackbar(
                                if (limitAmount == 0L) "Budget direset" else "Budget disimpan",
                            )
                        }.onFailure { err ->
                            snackbarHostState.showSnackbar(err.message ?: "Gagal menyimpan budget")
                        }
                    }
                },
                onDismiss = { editingBudgetCategory = null },
            )
        }

        if (showSettings) {
            SettingsSheet(
                preferences = themePrefs,
                categoryCount = categories.size,
                onThemeModeChange = { themePrefsStorage.setThemeMode(it) },
                onAccentPresetChange = { themePrefsStorage.setAccentPreset(it) },
                onOpenCategoryManager = {
                    showSettings = false
                    showCategoryManager = true
                },
                onExportJson = {
                    backupPicker.launchExport(DateUtils.formatBackupFileName())
                },
                onImportJson = {
                    backupPicker.launchImport()
                },
                onDismiss = { showSettings = false },
            )
        }

        pendingImportBackup?.let { (rawJson, payload) ->
            ImportBackupDialog(
                payload = payload,
                onConfirmImport = { mode ->
                    coroutineScope.launch {
                        runCatching {
                            repository.importBackupJson(rawJson, mode)
                        }.onSuccess {
                            pendingImportBackup = null
                            snackbarHostState.showSnackbar("Data backup berhasil dipulihkan")
                        }.onFailure { err ->
                            pendingImportBackup = null
                            snackbarHostState.showSnackbar(err.message ?: "Gagal memulihkan data backup")
                        }
                    }
                },
                onDismiss = { pendingImportBackup = null },
            )
        }

        if (showCategoryManager) {
            CategoryManagerSheet(
                categories = categories,
                onAddCategory = { name, colorHex, iconName ->
                    coroutineScope.launch {
                        runCatching {
                            repository.addCategory(
                                name = name,
                                colorHex = colorHex,
                                iconName = iconName,
                            )
                        }.onSuccess {
                            snackbarHostState.showSnackbar("Kategori ditambahkan")
                        }.onFailure { err ->
                            snackbarHostState.showSnackbar(err.message ?: "Gagal menambah kategori")
                        }
                    }
                },
                onUpdateCategory = { id, name, colorHex, iconName ->
                    coroutineScope.launch {
                        runCatching {
                            repository.updateCategory(
                                id = id,
                                name = name,
                                colorHex = colorHex,
                                iconName = iconName,
                            )
                        }.onSuccess {
                            snackbarHostState.showSnackbar("Kategori diperbarui")
                        }.onFailure { err ->
                            snackbarHostState.showSnackbar(err.message ?: "Gagal memperbarui kategori")
                        }
                    }
                },
                onDeleteCategory = { id ->
                    coroutineScope.launch {
                        runCatching { repository.deleteCategory(id) }
                            .onSuccess {
                                snackbarHostState.showSnackbar("Kategori dihapus")
                            }
                            .onFailure { err ->
                                snackbarHostState.showSnackbar(err.message ?: "Gagal menghapus kategori")
                            }
                    }
                },
                onDismiss = { showCategoryManager = false },
            )
        }
    }
}

private fun defaultEpochForMonth(monthKey: String): Long {
    if (monthKey == DateUtils.currentMonthKey()) {
        return DateUtils.currentEpochMs()
    }
    val parts = monthKey.split("-")
    val year = parts[0].toInt()
    val month = parts[1].toInt()
    return LocalDateTime(year, month, 1, 12, 0)
        .toInstant(TimeZone.currentSystemDefault())
        .toEpochMilliseconds()
}
