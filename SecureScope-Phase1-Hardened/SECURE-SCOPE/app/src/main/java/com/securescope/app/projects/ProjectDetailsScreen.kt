package com.securescope.app.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailsScreen(
    projectId: String,
    container: AppContainer,
    onBack: () -> Unit,
    onRemoved: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val project by container.projectRepository.observeProjectById(projectId)
        .collectAsStateWithLifecycle(initialValue = null)
    val files by container.fileRecordRepository.observeFilesForProject(projectId)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var confirmRemove by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(project?.name ?: "Project Details") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        val current = project
        if (current == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text("Project not found.")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Status: ${current.status.name}")
                        Text("Type: ${current.projectType.label}")
                        Text("Indexed Files: ${current.totalFiles}")
                        Text("Skipped Files: ${current.skippedFiles}")
                        Text("Inaccessible Files: ${current.inaccessibleFiles}")
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        scope.launch {
                            container.createAuditSessionUseCase(current.id)
                            statusNotice = "Audit session created with status NOT_RUN (no scanners active in Phase 1)."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Create Audit Session (Phase 1)") }
            }
            item {
                OutlinedButton(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) {
                    Text("View Audit History")
                }
            }
            item {
                OutlinedButton(onClick = { confirmRemove = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Remove Project Reference", color = MaterialTheme.colorScheme.error)
                }
            }
            statusNotice?.let { msg ->
                item {
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
            item {
                Text("File Inventory (${files.size} entries)", style = MaterialTheme.typography.titleMedium)
            }
            items(files.take(200), key = { it.id }) { file ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(file.relativePath, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${file.inspectionStatus.name} • ${file.fileSize} B • ${file.contentHash?.take(12) ?: "no hash"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text("Remove reference only?") },
            text = { Text("Original project files will remain completely untouched on disk.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    scope.launch {
                        container.removeProjectReferenceUseCase(projectId)
                        onRemoved()
                    }
                }) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) { Text("Cancel") }
            }
        )
    }
}
