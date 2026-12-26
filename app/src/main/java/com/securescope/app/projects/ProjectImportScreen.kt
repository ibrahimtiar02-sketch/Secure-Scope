package com.securescope.app.projects

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securescope.AppContainer
import com.securescope.core.common.AppResult
import com.securescope.core.fileaccess.ImportProgress
import com.securescope.domain.models.AppPreferences
import com.securescope.domain.models.ImportLimits
import com.securescope.domain.models.Project
import com.securescope.domain.models.ProjectStatus
import com.securescope.domain.models.ProjectType
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectImportScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onImported: (String) -> Unit
) {
    val prefs by container.preferencesRepository.observePreferences()
        .collectAsStateWithLifecycle(initialValue = AppPreferences())
    val scope = rememberCoroutineScope()

    var projectName by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isDirectory by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<ImportProgress?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var importJob by remember { mutableStateOf<Job?>(null) }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            container.safProjectImporter.takeReadOnlyPermission(uri)
            selectedUri = uri
            isDirectory = true
            errorMessage = null
        }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            container.safProjectImporter.takeReadOnlyPermission(uri)
            selectedUri = uri
            isDirectory = false
            errorMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import Project (Read-Only)") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Original project files are never modified, executed, or deleted. Access is strictly read-only via Android Storage Access Framework.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = projectName,
                onValueChange = { projectName = it },
                label = { Text("Project Name") },
                singleLine = true,
                enabled = !isImporting,
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { folderLauncher.launch(null) },
                    enabled = !isImporting,
                    modifier = Modifier.weight(1f)
                ) { Text("Select Folder") }
                OutlinedButton(
                    onClick = { fileLauncher.launch(arrayOf("*/*")) },
                    enabled = !isImporting,
                    modifier = Modifier.weight(1f)
                ) { Text("Select File") }
            }

            selectedUri?.let {
                Text(
                    text = "Source selected (${if (isDirectory) "Directory" else "File"}): read-only SAF handle ready.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = "Active limits: max ${prefs.maxFileSizeMb} MB/file, ${prefs.maxFileCount} files, depth ${prefs.maxNestingDepth}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isImporting) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                progress?.let {
                    Text("Discovered: ${it.discovered} | Indexed: ${it.indexed} | Skipped/Errors: ${it.skippedOrFailed}")
                }
                OutlinedButton(onClick = { importJob?.cancel() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel Import Safely")
                }
            } else {
                Button(
                    onClick = {
                        val uri = selectedUri
                        if (projectName.isBlank()) {
                            errorMessage = "Enter a project name."
                            return@Button
                        }
                        if (uri == null) {
                            errorMessage = "Select a folder or file first."
                            return@Button
                        }
                        errorMessage = null
                        isImporting = true
                        importJob = scope.launch {
                            val projectId = UUID.randomUUID().toString()
                            val limits = ImportLimits(
                                maxFileSizeBytes = prefs.maxFileSizeMb.toLong() * 1024L * 1024L,
                                maxFileCount = prefs.maxFileCount,
                                maxNestingDepth = prefs.maxNestingDepth
                            )
                            val result = container.safProjectImporter.importFromUri(
                                projectId = projectId,
                                sourceUri = uri,
                                isDirectory = isDirectory,
                                limits = limits,
                                onProgress = { p -> progress = p }
                            )
                            isImporting = false
                            when (result) {
                                is AppResult.Failure -> errorMessage = result.message
                                is AppResult.Success -> {
                                    val (records, summary) = result.data
                                    val status = when {
                                        summary.cancelled -> ProjectStatus.CANCELLED
                                        summary.skippedSizeLimit + summary.skippedPathRejected +
                                            summary.skippedDepthLimit + summary.inaccessibleCount +
                                            summary.errorCount > 0 -> ProjectStatus.PARTIAL_IMPORT
                                        else -> ProjectStatus.READY
                                    }
                                    val project = Project(
                                        id = projectId,
                                        name = projectName.trim(),
                                        sourceUri = uri.toString(),
                                        projectType = ProjectType.UNKNOWN,
                                        importedAt = System.currentTimeMillis(),
                                        status = status,
                                        totalFiles = summary.indexedCount,
                                        skippedFiles = summary.skippedSizeLimit + summary.skippedPathRejected + summary.skippedDepthLimit,
                                        inaccessibleFiles = summary.inaccessibleCount
                                    )
                                    container.projectRepository.upsertProject(project)
                                    container.fileRecordRepository.replaceFilesForProject(projectId, records)
                                    onImported(projectId)
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Read-Only Import")
                }
            }

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
