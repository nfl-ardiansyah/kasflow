package com.nopalarip.kasflow.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val label: String,
    val icon: ImageVector,
    val supportsQuickAdd: Boolean,
    val supportsMonthSelector: Boolean,
) {
    DASHBOARD("Dashboard", Icons.Rounded.Dashboard, supportsQuickAdd = true, supportsMonthSelector = true),
    INCOME("Income", Icons.Rounded.ArrowDownward, supportsQuickAdd = true, supportsMonthSelector = true),
    EXPENSE("Expense", Icons.Rounded.ArrowUpward, supportsQuickAdd = true, supportsMonthSelector = true),
    BUDGET("Budget", Icons.Rounded.AccountBalanceWallet, supportsQuickAdd = false, supportsMonthSelector = true),
    REPORTS("Reports", Icons.Rounded.BarChart, supportsQuickAdd = false, supportsMonthSelector = false),
}
