package com.securescope.app.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About Secure Scope") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Secure Scope", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Version: 1.0.0 – Foundation Specification")
            Text("Principle: Evidence Before Claims.", color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Status:\n• Phase 1 (Foundation & Core Architecture): Implemented\n• Phases 2–10: Planned, not implemented\n• Security Certification: Not issued",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "No fake functionality. No fabricated results. Original project files remain strictly read-only.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
