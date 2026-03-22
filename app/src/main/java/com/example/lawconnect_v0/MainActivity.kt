package com.example.lawconnect_v0

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
<<<<<<< HEAD
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
=======
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
<<<<<<< HEAD
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
=======
import androidx.compose.ui.graphics.Color
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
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
<<<<<<< HEAD
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color(0xFF2EC4B6))
=======
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
    }
}

@Composable
fun LawconnectTheme(content: @Composable () -> Unit) {
    val darkColorScheme = darkColorScheme(
<<<<<<< HEAD
        primary = Color(0xFF3B82F6),       // Electric Blue
        onPrimary = Color.White,
        secondary = Color(0xFF2EC4B6),     // Teal
        onSecondary = Color.White,
        tertiary = Color(0xFF7C3AED),      // Purple
        background = Color(0xFF0F172A),    // Midnight Blue
        onBackground = Color.White,
        surface = Color(0xFF1E293B),       // Secondary Background
        onSurface = Color.White,
        surfaceVariant = Color(0x33FFFFFF), // For Glassmorphism
        onSurfaceVariant = Color(0xFF94A3B8),
        error = Color(0xFFEF4444)
    )

    val typography = Typography(
        headlineMedium = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            letterSpacing = 0.sp
        ),
        headlineSmall = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            letterSpacing = 0.15.sp
        ),
        bodyLarge = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            letterSpacing = 0.5.sp
        ),
        bodyMedium = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            letterSpacing = 0.25.sp
        )
    )

    val shapes = Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(24.dp)
=======
        primary = Color(0xFF1A237E),
        secondary = Color(0xFF455A64),
        background = Color(0xFF121212),
        surface = Color(0xFF1E1E1E),
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
    )

    MaterialTheme(
        colorScheme = darkColorScheme,
<<<<<<< HEAD
        typography = typography,
        shapes = shapes,
=======
        typography = Typography(),
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
        content = content
    )
}

<<<<<<< HEAD
object AppGradients {
    val Primary = Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF2EC4B6)))
    val Secondary = Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF3B82F6)))
    val GlassBackground = Color(0x1AFFFFFF)
}

@Composable
fun MainNavigation(authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val navController = rememberNavController()
=======
@Composable
fun MainNavigation(authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
    val logoutState by authViewModel.logoutState.collectAsState()

    LaunchedEffect(logoutState) {
        if (logoutState is AuthViewModel.LogoutState.Success) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
            authViewModel.resetLogoutState()
        }
    }
    
<<<<<<< HEAD
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
=======
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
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
