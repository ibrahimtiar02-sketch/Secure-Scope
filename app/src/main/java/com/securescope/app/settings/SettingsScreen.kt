package com.securescope.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securescope.AppContainer
import com.securescope.core.logging.SecureLogger
import com.securescope.domain.models.AppPreferences
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val prefs by container.preferencesRepository.observePreferences()
        .collectAsStateWithLifecycle(initialValue = AppPreferences())
    val scope = rememberCoroutineScope()

    var maxFileMb by remember { mutableStateOf(prefs.maxFileSizeMb.toString()) }
    var maxFiles by remember { mutableStateOf(prefs.maxFileCount.toString()) }
    var maxDepth by remember { mutableStateOf(prefs.maxNestingDepth.toString()) }
    var savedMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(prefs) {
        maxFileMb = prefs.maxFileSizeMb.toString()
        maxFiles = prefs.maxFileCount.toString()
        maxDepth = prefs.maxNestingDepth.toString()
        SecureLogger.redactPaths = prefs.redactPathsInLogs
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Limits") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Configurable Import Safeguards", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = maxFileMb,
                onValueChange = { maxFileMb = it.filter(Char::isDigit) },
                label = { Text("Max File Size (MB, 1–512)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = maxFiles,
                onValueChange = { maxFiles = it.filter(Char::isDigit) },
                label = { Text("Max File Count (10–100000)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = maxDepth,
                onValueChange = { maxDepth = it.filter(Char::isDigit) },
                label = { Text("Max Nesting Depth (2–64)") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Redact private paths in logs")
                Switch(
                    checked = prefs.redactPathsInLogs,
                    onCheckedChange = { enabled ->
                        scope.launch { container.preferencesRepository.updateRedactPathsInLogs(enabled) }
                    }
                )
            }
            Button(
                onClick = {
                    val mb = maxFileMb.toIntOrNull() ?: 50
                    val count = maxFiles.toIntOrNull() ?: 10_000
                    val depth = maxDepth.toIntOrNull() ?: 16
                    scope.launch {
                        container.preferencesRepository.updateLimits(mb, count, depth)
                        savedMsg = "Preferences saved to DataStore."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save Settings") }

            savedMsg?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            Text(
                "Privacy: Secure Scope Phase 1 requests no INTERNET permission and never uploads project files.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
