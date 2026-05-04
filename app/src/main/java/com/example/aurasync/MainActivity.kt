package com.example.aurasync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aurasync.data.model.AuthResponse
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
import com.example.aurasync.ui.onboarding.OnboardingScreen
import com.example.aurasync.ui.phq9.Phq9Screen
import com.example.aurasync.ui.phq9.Phq9ViewModel
import com.example.aurasync.ui.pmq9.Pmq9Screen
import com.example.aurasync.ui.pmq9.Pmq9ViewModel
import com.example.aurasync.ui.report.ReportScreen
import com.example.aurasync.ui.report.ReportViewModel
import com.example.aurasync.ui.settings.SettingsScreen
import com.example.aurasync.ui.settings.SettingsViewModel
import com.example.aurasync.ui.theme.AurasyncTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AurasyncTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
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
                                    if (authData.email.contains("doctor")) {
                                        navController.navigate("clinician_dashboard") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate("dashboard") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                        composable("dashboard") {
                            val viewModel: DashboardViewModel = hiltViewModel()
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToPhq9 = { navController.navigate("phq9") },
                                onNavigateToPmq9 = { navController.navigate("pmq9") },
                                onNavigateToReports = { navController.navigate("reports") },
                                onNavigateToSettings = { navController.navigate("settings") },
                                onNavigateToHelp = { navController.navigate("help_center") },
                                onNavigateToCrisis = { navController.navigate("crisis_resources") }
                            )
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
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("onboarding") {
                            OnboardingScreen(
                                onOnboardingFinished = {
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
}
