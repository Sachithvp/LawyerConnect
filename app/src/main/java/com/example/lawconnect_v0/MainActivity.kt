package com.example.lawconnect_v0

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lawconnect_v0.data.LegalDatabase
import com.example.lawconnect_v0.data.LegalRepository
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = LegalDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = LegalRepository(database.userDao(), database.caseDao(), database.leadDao())
        
        setContent {
            val authViewModel: AuthViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return AuthViewModel(repository) as T
                    }
                }
            )

            val caseViewModel: CaseViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CaseViewModel(repository) as T
                    }
                }
            )
            
            LawconnectTheme {
                val isLoading by authViewModel.isLoading.collectAsState()
                
                if (isLoading) {
                    LoadingScreen()
                } else {
                    MainNavigation(authViewModel, caseViewModel)
                }
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun LawconnectTheme(content: @Composable () -> Unit) {
    val darkColorScheme = darkColorScheme(
        primary = Color(0xFF1A237E),
        secondary = Color(0xFF455A64),
        background = Color(0xFF121212),
        surface = Color(0xFF1E1E1E),
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
    )

    MaterialTheme(
        colorScheme = darkColorScheme,
        typography = Typography(),
        content = content
    )
}

@Composable
fun MainNavigation(authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()
    val logoutState by authViewModel.logoutState.collectAsState()

    LaunchedEffect(logoutState) {
        if (logoutState is AuthViewModel.LogoutState.Success) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
            authViewModel.resetLogoutState()
        }
    }
    
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) { LoginScreen(navController, authViewModel) }
            composable(Screen.Register.route) { RegisterScreen(navController, authViewModel) }
            composable(Screen.PendingVerification.route) { PendingVerificationScreen(navController, authViewModel) }
            
            composable(Screen.ClientDashboard.route) {
                ClientDashboard(navController, authViewModel, caseViewModel)
            }
            composable(Screen.LawyerDashboard.route) {
                LawyerDashboard(navController, authViewModel, caseViewModel)
            }
            composable(Screen.StudentDashboard.route) {
                StudentDashboard(navController, authViewModel, caseViewModel)
            }
            composable(Screen.AdminDashboard.route) {
                AdminDashboard(navController, authViewModel)
            }
            composable(Screen.LawyerDiscovery.route) {
                LawyerDiscoveryScreen(navController, authViewModel, caseViewModel)
            }
            composable(
                route = Screen.CaseDetail.route,
                arguments = listOf(navArgument("caseId") { type = NavType.IntType })
            ) { backStackEntry ->
                val caseId = backStackEntry.arguments?.getInt("caseId") ?: 0
                CaseDetailScreen(caseId, navController, authViewModel, caseViewModel)
            }
            composable(
                route = Screen.CaseLeads.route,
                arguments = listOf(navArgument("caseId") { type = NavType.IntType })
            ) { backStackEntry ->
                val caseId = backStackEntry.arguments?.getInt("caseId") ?: 0
                CaseLeadsScreen(caseId, navController, authViewModel, caseViewModel)
            }
            composable(
                route = Screen.Profile.route,
                arguments = listOf(navArgument("userId") { type = NavType.IntType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getInt("userId") ?: 0
                ProfileScreen(userId, navController, authViewModel)
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(navController, authViewModel)
            }
        }
    }
}
