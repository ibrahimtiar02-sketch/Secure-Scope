package com.securescope.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.securescope.AppContainer
import com.securescope.app.about.AboutScreen
import com.securescope.app.dashboard.DashboardScreen
import com.securescope.app.projects.ProjectDetailsScreen
import com.securescope.app.projects.ProjectImportScreen
import com.securescope.app.projects.ProjectsScreen
import com.securescope.app.scanner.AuditHistoryScreen
import com.securescope.app.settings.SettingsScreen
import com.securescope.app.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val PROJECTS = "projects"
    const val PROJECT_IMPORT = "project_import"
    const val PROJECT_DETAILS = "project_details/{projectId}"
    const val AUDIT_HISTORY = "audit_history"
    const val SETTINGS = "settings"
    const val ABOUT = "about"

    fun projectDetails(projectId: String) = "project_details/$projectId"
}

@Composable
fun SecureScopeNavGraph(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                container = container,
                onNavigateProjects = { navController.navigate(Routes.PROJECTS) },
                onNavigateImport = { navController.navigate(Routes.PROJECT_IMPORT) },
                onNavigateHistory = { navController.navigate(Routes.AUDIT_HISTORY) },
                onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateAbout = { navController.navigate(Routes.ABOUT) }
            )
        }
        composable(Routes.PROJECTS) {
            ProjectsScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onNavigateImport = { navController.navigate(Routes.PROJECT_IMPORT) },
                onOpenProject = { id -> navController.navigate(Routes.projectDetails(id)) }
            )
        }
        composable(Routes.PROJECT_IMPORT) {
            ProjectImportScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onImported = { projectId ->
                    navController.navigate(Routes.projectDetails(projectId)) {
                        popUpTo(Routes.PROJECT_IMPORT) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Routes.PROJECT_DETAILS,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStack ->
            val projectId = backStack.arguments?.getString("projectId").orEmpty()
            ProjectDetailsScreen(
                projectId = projectId,
                container = container,
                onBack = { navController.popBackStack() },
                onRemoved = { navController.popBackStack() },
                onOpenHistory = { navController.navigate(Routes.AUDIT_HISTORY) }
            )
        }
        composable(Routes.AUDIT_HISTORY) {
            AuditHistoryScreen(
                container = container,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                container = container,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
