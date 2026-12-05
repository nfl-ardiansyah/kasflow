package com.nopalarip.kasflow.di

import com.nopalarip.kasflow.data.backup.JsonBackupManager
import com.nopalarip.kasflow.data.local.DatabaseFactory
import com.nopalarip.kasflow.data.local.FinanceDatabase
import com.nopalarip.kasflow.data.local.buildFinanceDatabase
import com.nopalarip.kasflow.data.repository.FinanceRepository
import org.koin.dsl.module

val appModule = module {
    single<FinanceDatabase> { buildFinanceDatabase(get<DatabaseFactory>()) }
    single { get<FinanceDatabase>().categoryDao() }
    single { get<FinanceDatabase>().incomeDao() }
    single { get<FinanceDatabase>().expenseDao() }
    single { get<FinanceDatabase>().budgetDao() }
    single { get<FinanceDatabase>().backupTransactionDao() }

    single { JsonBackupManager() }
    single {
        FinanceRepository(
            categoryDao = get(),
            incomeDao = get(),
            expenseDao = get(),
            budgetDao = get(),
            backupTransactionDao = get(),
            backupManager = get(),
        )
    }
}
