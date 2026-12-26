package com.securescope

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.securescope.app.navigation.SecureScopeNavGraph
import com.securescope.app.ui.theme.SecureScopeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SecureScopeApplication
        setContent {
            SecureScopeTheme {
                SecureScopeNavGraph(container = app.container)
            }
        }
    }
}
