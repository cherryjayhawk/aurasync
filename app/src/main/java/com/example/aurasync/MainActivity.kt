package com.example.aurasync

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.aurasync.data.model.AuthResponse
import com.example.aurasync.ui.analytics.AnalyticsScreen
import com.example.aurasync.ui.auth.LoginScreen
import com.example.aurasync.ui.auth.LoginViewModel
import com.example.aurasync.ui.auth.RegisterScreen
import com.example.aurasync.ui.auth.RegisterViewModel
import com.example.aurasync.ui.clinician.ClinicianDashboardScreen
import com.example.aurasync.ui.clinician.ClinicianViewModel
import com.example.aurasync.ui.clinician.PatientDetailScreen
import com.example.aurasync.ui.clinician.PatientDetailViewModel
import com.example.aurasync.ui.dashboard.DashboardScreen
import com.example.aurasync.ui.dashboard.DashboardViewModel
import com.example.aurasync.ui.help.CrisisResourcesScreen
import com.example.aurasync.ui.help.HelpCenterScreen
import com.example.aurasync.ui.journal.JournalScreen
import com.example.aurasync.ui.journal.JournalViewModel
import com.example.aurasync.ui.onboarding.OnboardingScreen
import com.example.aurasync.ui.phq9.Phq9Screen
import com.example.aurasync.ui.phq9.Phq9ViewModel
import com.example.aurasync.ui.pmq9.Pmq9Screen
import com.example.aurasync.ui.pmq9.Pmq9ViewModel
import com.example.aurasync.ui.report.ReportScreen
import com.example.aurasync.ui.report.ReportViewModel
import com.example.aurasync.ui.settings.SettingsScreen
import com.example.aurasync.ui.settings.SettingsViewModel
import com.example.aurasync.ui.sleep.SleepScreen
import com.example.aurasync.ui.sleep.SleepViewModel
import com.example.aurasync.ui.theme.AurasyncTheme
import dagger.hilt.android.AndroidEntryPoint

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("dashboard", "Beranda", Icons.Default.Home)
    object Analytics : Screen("analytics", "Monitor", Icons.Default.Analytics)
    object Journal : Screen("journal", "Jurnal", Icons.Default.Book)
    object Profile : Screen("settings", "Profil", Icons.Default.Person)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            AurasyncTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val items = listOf(
                    Screen.Home,
                    Screen.Analytics,
                    Screen.Journal,
                    Screen.Profile
                )

                val showBottomBar = currentDestination?.route in items.map { it.route }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                items.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = null) },
                                        label = { Text(screen.title) },
                                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            val viewModel: LoginViewModel = hiltViewModel()
                            LoginScreen(
                                viewModel = viewModel,
                                onNavigateToRegister = { navController.navigate("register") },
                                onLoginSuccess = { authData ->
                                    // Route based on role from user metadata
                                    if (authData.user.role == "clinician") {
                                        navController.navigate("clinician_dashboard") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    } else {
                                        // Check onboarding status — SettingsVM will handle routing
                                        navController.navigate("onboarding_check") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                        // Onboarding gate: checks if onboarding completed, routes accordingly
                        composable("onboarding_check") {
                            val settingsViewModel: SettingsViewModel = hiltViewModel()
                            val settingsState by settingsViewModel.uiState.collectAsState()
                            
                            LaunchedEffect(settingsState.isOnboardingCompleted) {
                                if (settingsState.isOnboardingCompleted) {
                                    navController.navigate("dashboard") {
                                        popUpTo("onboarding_check") { inclusive = true }
                                    }
                                } else {
                                    navController.navigate("onboarding") {
                                        popUpTo("onboarding_check") { inclusive = true }
                                    }
                                }
                            }
                        }
                        composable("dashboard") {
                            val viewModel: DashboardViewModel = hiltViewModel()
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToPhq9 = { navController.navigate("phq9") },
                                onNavigateToPmq9 = { navController.navigate("pmq9") },
                                onNavigateToSleep = { navController.navigate("sleep") },
                                onNavigateToMedicine = { navController.navigate("medicine") },
                                onNavigateToHelp = { navController.navigate("help_center") },
                                onNavigateToCrisis = { navController.navigate("crisis_resources") }
                            )
                        }
                        composable("analytics") {
                            val dashboardViewModel: DashboardViewModel = hiltViewModel()
                            val sleepViewModel: SleepViewModel = hiltViewModel()
                            AnalyticsScreen(
                                dashboardViewModel = dashboardViewModel,
                                sleepViewModel = sleepViewModel,
                                onNavigateToReports = { navController.navigate("reports") }
                            )
                        }
                        composable("sleep") {
                            val viewModel: SleepViewModel = hiltViewModel()
                            SleepScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("medicine") {
                            com.example.aurasync.ui.medicine.MedicineScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("journal") {
                            val viewModel: JournalViewModel = hiltViewModel()
                            JournalScreen(viewModel = viewModel)
                        }
                        composable("reports") {
                            val viewModel: ReportViewModel = hiltViewModel()
                            ReportScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("clinician_dashboard") {
                            val viewModel: ClinicianViewModel = hiltViewModel()
                            ClinicianDashboardScreen(
                                viewModel = viewModel,
                                onNavigateToPatientDetail = { id -> navController.navigate("patient_detail/$id") },
                                onLogout = { navController.navigate("login") { popUpTo(0) } }
                            )
                        }
                        composable("patient_detail/{patientId}") { backStackEntry ->
                            val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
                            val viewModel: PatientDetailViewModel = hiltViewModel()
                            PatientDetailScreen(
                                patientId = patientId,
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("settings") {
                            val viewModel: SettingsViewModel = hiltViewModel()
                            SettingsScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onLogout = { navController.navigate("login") { popUpTo(0) } }
                            )
                        }
                        composable("onboarding") {
                            val settingsViewModel: SettingsViewModel = hiltViewModel()
                            OnboardingScreen(
                                onOnboardingFinished = {
                                    settingsViewModel.completeOnboarding()
                                    navController.navigate("dashboard") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("help_center") {
                            HelpCenterScreen(onNavigateBack = { navController.popBackStack() })
                        }
                        composable("crisis_resources") {
                            val viewModel: SettingsViewModel = hiltViewModel()
                            val uiState by viewModel.uiState.collectAsState()
                            CrisisResourcesScreen(
                                emergencyContactName = uiState.emergencyContactName,
                                emergencyContactPhone = uiState.emergencyContactPhone,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("register") {
                            val viewModel: RegisterViewModel = hiltViewModel()
                            RegisterScreen(
                                viewModel = viewModel,
                                onNavigateToLogin = { navController.popBackStack() },
                                onRegisterSuccess = { navController.navigate("login") }
                            )
                        }
                        composable("phq9") {
                            val viewModel: Phq9ViewModel = hiltViewModel()
                            Phq9Screen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("pmq9") {
                            val viewModel: Pmq9ViewModel = hiltViewModel()
                            Pmq9Screen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
    }
}
