package com.securescope.app.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securescope.AppContainer
import com.securescope.domain.models.DashboardSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    container: AppContainer,
    onNavigateProjects: () -> Unit,
    onNavigateImport: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateAbout: () -> Unit
) {
    val summary by container.observeDashboardSummaryUseCase()
        .collectAsStateWithLifecycle(
            initialValue = DashboardSummary(
                projectCount = 0,
                auditSessionCount = 0,
                indexedFileCount = 0,
                registeredScannerCount = container.registeredScanners.size
            )
        )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Secure Scope") }) }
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
                text = "Phase 1 — Foundation & Core Architecture",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Evidence Before Claims. Counts below come directly from the local Room database. No automated vulnerability scanners are active in Phase 1.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("Projects", summary.projectCount.toString(), Modifier.weight(1f))
                MetricCard("Audit Sessions", summary.auditSessionCount.toString(), Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("Indexed Files", summary.indexedFileCount.toString(), Modifier.weight(1f))
                MetricCard("Active Scanners", summary.registeredScannerCount.toString(), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(onClick = onNavigateImport, modifier = Modifier.fillMaxWidth()) {
                Text("Import Project (Read-Only SAF)")
            }
            OutlinedButton(onClick = onNavigateProjects, modifier = Modifier.fillMaxWidth()) {
                Text("Manage Projects")
            }
            OutlinedButton(onClick = onNavigateHistory, modifier = Modifier.fillMaxWidth()) {
                Text("Audit History")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onNavigateSettings, modifier = Modifier.weight(1f)) {
                    Text("Settings")
                }
                OutlinedButton(onClick = onNavigateAbout, modifier = Modifier.weight(1f)) {
                    Text("About")
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
