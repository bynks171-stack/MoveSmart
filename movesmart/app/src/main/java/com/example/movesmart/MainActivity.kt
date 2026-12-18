/*
 * This file serves as the main entry point for the MoveSmart application, managing top-level navigation and authentication.
 */

package com.example.movesmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import com.example.movesmart.components.BottomNavigationBar
import com.example.movesmart.database.HealthDataRepository
import com.example.movesmart.health.HealthConnectManager
import com.example.movesmart.models.NavigationItem
import com.example.movesmart.models.SampleData
import com.example.movesmart.ui.screens.*
import com.example.movesmart.ui.theme.AppBackground
import com.example.movesmart.ui.theme.MoveSmartTheme
import com.example.movesmart.viewmodel.AuthViewModel
import com.example.movesmart.viewmodel.AuthViewModelFactory
import com.example.movesmart.viewmodel.AuthState
import com.example.movesmart.viewmodel.LumiChatViewModel
import com.example.movesmart.viewmodel.LumiChatViewModelFactory
import com.google.firebase.auth.FirebaseAuth

/**
 * This code defines the different top-level screens available in the app before entering the main dashboard.
 */
enum class AppScreen {
    LOGIN, SIGN_UP, ONBOARDING, HEALTH_CONNECT, MAIN
}

/**
 * This code manages the activity lifecycle, initialises core dependencies, and sets up the root UI content.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // This code initialises the central health data repository for the whole application
        val repository = HealthDataRepository(applicationContext)
        
        // This code sets up the authentication view model factory for user login and registration
        val authViewModelFactory = AuthViewModelFactory(repository)
        
        // This code initialises the health connect manager to interface with the system's health data
        val healthConnectManager = HealthConnectManager(applicationContext)

        setContent {
            MoveSmartTheme {
                // This code retrieves the main authentication view model to monitor the user's login state
                val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
                val authState by authViewModel.authState.collectAsState()
                
                // This code tracks which screen is currently being displayed to the user
                var currentScreen by remember { 
                    mutableStateOf(if (FirebaseAuth.getInstance().currentUser != null) AppScreen.MAIN else AppScreen.LOGIN) 
                }

                // This code automatically switches screens when the user's authentication status changes
                LaunchedEffect(authState) {
                    when (authState) {
                        is AuthState.Authenticated -> {
                            // This code moves the user to the main dashboard if they have successfully logged in
                            if (currentScreen == AppScreen.LOGIN || currentScreen == AppScreen.SIGN_UP) {
                                currentScreen = AppScreen.MAIN
                            }
                        }
                        is AuthState.Unauthenticated -> {
                            // This code returns the user to the login screen if they are not authenticated
                            currentScreen = AppScreen.LOGIN
                        }
                        else -> {}
                    }
                }
                
                // This code renders the appropriate screen based on the current navigation state
                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        AppScreen.LOGIN -> {
                            LoginScreen(
                                viewModel = authViewModel,
                                onSuccess = { currentScreen = AppScreen.MAIN },
                                onSignUpClick = { currentScreen = AppScreen.SIGN_UP },
                                onForgotPasswordClick = { /* This code would handle a forgotten password request */ }
                            )
                        }
                        AppScreen.SIGN_UP -> {
                            SignUpScreen(
                                viewModel = authViewModel,
                                onSuccess = { currentScreen = AppScreen.ONBOARDING },
                                onLoginClick = { currentScreen = AppScreen.LOGIN }
                            )
                        }
                        AppScreen.ONBOARDING -> {
                            OnboardingScreen(
                                onContinueClick = { currentScreen = AppScreen.HEALTH_CONNECT }
                            )
                        }
                        AppScreen.HEALTH_CONNECT -> {
                            val scope = rememberCoroutineScope()
                            // This code sets up a launcher to handle permissions for Health Connect
                            val permissionsLauncher = rememberLauncherForActivityResult(
                                healthConnectManager.createPermissionRequestContract()
                            ) { granted ->
                                scope.launch {
                                    // This code proceeds to the main screen after the permission request is handled
                                    currentScreen = AppScreen.MAIN
                                }
                            }

                            HealthConnectPermissionScreen(
                                onAllowClick = {
                                    scope.launch {
                                        // This code checks if permissions are already granted before launching the request
                                        if (healthConnectManager.hasAllPermissions()) {
                                            currentScreen = AppScreen.MAIN
                                        } else {
                                            permissionsLauncher.launch(healthConnectManager.permissions)
                                        }
                                    }
                                },
                                onSkipClick = { currentScreen = AppScreen.MAIN }
                            )
                        }
                        AppScreen.MAIN -> {
                            // This code retrieves the current user's unique identifier from Firebase
                            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                            
                            // This code displays the main dashboard content for an authenticated user
                            MoveSmartAppContent(
                                repository = repository,
                                healthConnectManager = healthConnectManager,
                                userId = userId,
                                onLogout = { 
                                    // This code triggers the logout process in the view model
                                    authViewModel.logout()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * This code defines the layout for the main application experience, including the bottom navigation and feature screens.
 */
@Composable
fun MoveSmartAppContent(
    repository: HealthDataRepository,
    healthConnectManager: HealthConnectManager,
    userId: String,
    onLogout: () -> Unit
) {
    // This code tracks which navigation item is currently selected by the user
    var selectedNavItem by remember { mutableStateOf(NavigationItem.HOME) }
    
    // This code initialises the view model for health scoring using the specific user's ID
    val scoreViewModel: com.example.movesmart.scoring.ScoreViewModel = viewModel(
        key = userId,
        factory = com.example.movesmart.scoring.ScoreViewModelFactory(repository, healthConnectManager, userId)
    )

    // This code initialises the view model for the AI-powered Lumi chat feature
    val lumiViewModel: LumiChatViewModel = viewModel(
        factory = LumiChatViewModelFactory()
    )

    // This code ensures Health Connect is ready as soon as the main content is displayed
    LaunchedEffect(Unit) {
        healthConnectManager.checkHealthConnectStatus()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // This code displays the navigation bar at the bottom of the screen
            BottomNavigationBar(
                selectedItem = selectedNavItem,
                onItemSelected = { selectedNavItem = it }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(AppBackground)
        ) {
            // This code performs a switch to display the screen selected in the bottom navigation
            when (selectedNavItem) {
                NavigationItem.HOME -> {
                    HomeScreen(viewModel = scoreViewModel)
                }
                NavigationItem.SUMMARY -> {
                    SummaryScreen()
                }
                NavigationItem.INSIGHTS -> {
                    InsightsScreen(viewModel = scoreViewModel)
                }
                NavigationItem.LUMI_AI -> {
                    LumiChatScreen(viewModel = lumiViewModel)
                }
                NavigationItem.SETTINGS -> {
                    SettingsScreen(
                        accountSettings = SampleData.accountSettings,
                        preferencesSettings = SampleData.preferencesSettings,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
