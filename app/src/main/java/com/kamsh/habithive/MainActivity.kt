package com.kamsh.habithive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kamsh.habithive.presentation.screen.AccountScreen
import com.kamsh.habithive.presentation.screen.AccountabilityScreen
import com.kamsh.habithive.presentation.screen.BadgesScreen
import com.kamsh.habithive.presentation.screen.BrowseHabitsScreen
import com.kamsh.habithive.presentation.screen.HomeScreen

import com.kamsh.habithive.presentation.screen.LoginScreen
import com.kamsh.habithive.presentation.screen.SplashScreen
import com.kamsh.habithive.ui.theme.HabitHiveTheme
import com.kamsh.habithive.presentation.viewmodel.AuthState
import com.kamsh.habithive.presentation.viewmodel.AuthViewModel
import com.kamsh.habithive.presentation.viewmodel.ViewModelFactory
import com.kamsh.habithive.util.Logger

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            Logger.d("MainActivity onCreate starting")
            super.onCreate(savedInstanceState)
            Logger.d("MainActivity super.onCreate completed")
            setContent {
                HabitHiveTheme {
                    val context = LocalContext.current
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                                return AuthViewModel(context) as T
                            }
                        }
                    )
                    val habitViewModel: com.kamsh.habithive.presentation.viewmodel.HabitViewModel = viewModel {
                        com.kamsh.habithive.presentation.viewmodel.HabitViewModel(context)
                    }
                    val authState by authViewModel.authState.collectAsState()
                    
                    // Clear habits when user signs out
                    LaunchedEffect(authState) {
                        if (authState is AuthState.Unauthenticated) {
                            habitViewModel.clearHabits()
                        }
                    }
                    
                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onNavigateToNext = {
                                    val destination = when (authState) {
                                        is AuthState.Authenticated -> "home"
                                        else -> "login"
                                    }
                                    navController.navigate(destination) {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("login") {
                            LoginScreen(
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                viewModel = authViewModel
                            )
                        }
                        
                        composable("home") {
                            HomeScreen(
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                onNavigateToAccount = {
                                    navController.navigate("account")
                                },
                                onNavigateToPartners = {
                                    navController.navigate("partners")
                                },
                                onNavigateToBrowse = {
                                    navController.navigate("browse")
                                },
                                onNavigateToBadges = {
                                    navController.navigate("badges")
                                },
                                onNavigateToLeaderboard = {
                                    navController.navigate("leaderboard")
                                },
                                habitViewModel = habitViewModel,
                                authViewModel = authViewModel
                            )
                        }
                        
                        composable("account") {
                            AccountScreen(
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                authViewModel = authViewModel
                            )
                        }
                        
                        composable("partners") {
                            AccountabilityScreen(
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        
                        composable("browse") {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val communityViewModel: com.kamsh.habithive.presentation.viewmodel.CommunityViewModel = androidx.lifecycle.viewmodel.compose.viewModel { com.kamsh.habithive.presentation.viewmodel.CommunityViewModel(context) }
                            // Use shared habitViewModel from MainActivity
                            
                            // Load joined habits when screen opens
                            LaunchedEffect(authState) {
                                val state = authState
                                if (state is AuthState.Authenticated) {
                                    communityViewModel.loadUserJoinedHabits(state.user.id)
                                }
                            }
                            
                            BrowseHabitsScreen(
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onJoinHabit = { habit ->
                                    val state = authState
                                    if (state is AuthState.Authenticated) {
                                        try {
                                            communityViewModel.joinHabit(habit.id, state.user.id)
                                            // Refresh user habits to show joined habit
                                            habitViewModel.refreshHabits(state.user.id)
                                        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
                                            Logger.e("Authentication error when joining habit", e)
                                            // Navigate to login to re-authenticate
                                            navController.navigate("login") {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        } catch (e: Exception) {
                                            Logger.e("Error joining habit", e)
                                        }
                                    }
                                },
                                communityViewModel = communityViewModel
                            )
                        }
                        
                        composable("badges") {
                            BadgesScreen(
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        
                        composable("leaderboard") {
                            com.kamsh.habithive.presentation.screen.LeaderboardScreen(
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.e("MainActivity onCreate failed", e)
            throw e
        }
    }
}