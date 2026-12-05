package com.nopalarip.kasflow.ui.platform

import androidx.compose.runtime.Composable

interface BackupFilePickerLauncher {
    fun launchExport(suggestedFileName: String)
    fun launchImport()
}

@Composable
expect fun rememberBackupFilePicker(
    onExportTargetReady: (writer: suspend (String) -> Result<Unit>) -> Unit,
    onImportContentLoaded: (Result<String>) -> Unit,
): BackupFilePickerLauncher
