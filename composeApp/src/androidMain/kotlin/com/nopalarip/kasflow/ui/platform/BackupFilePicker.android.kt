package com.nopalarip.kasflow.ui.platform

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberBackupFilePicker(
    onExportTargetReady: (writer: suspend (String) -> Result<Unit>) -> Unit,
    onImportContentLoaded: (Result<String>) -> Unit,
): BackupFilePickerLauncher {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        onExportTargetReady { jsonContent ->
            withContext(Dispatchers.IO) {
                runCatching {
                    val stream = context.contentResolver.openOutputStream(uri)
                        ?: error("Tidak dapat membuka file tujuan.")
                    stream.use { output ->
                        output.write(jsonContent.toByteArray(Charsets.UTF_8))
                        output.flush()
                    }
                }
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val contentResult = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = context.contentResolver.openInputStream(uri)
                        ?: error("Tidak dapat membaca file backup.")
                    stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
            }
            onImportContentLoaded(contentResult)
        }
    }

    return remember(createDocumentLauncher, openDocumentLauncher) {
        object : BackupFilePickerLauncher {
            override fun launchExport(suggestedFileName: String) {
                createDocumentLauncher.launch(suggestedFileName)
            }

            override fun launchImport() {
                openDocumentLauncher.launch(arrayOf("application/json", "text/plain"))
            }
        }
    }
}
