package com.yazilim.grindly.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.yazilim.grindly.R
import com.yazilim.grindly.ui.auth.AuthScreen
import com.yazilim.grindly.ui.onboarding.HeroCreationScreen
import com.yazilim.grindly.ui.theme.GrindlyTheme

@Composable
fun GrindlyNavHost(
    rootViewModel: RootViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val startupState by rootViewModel.startupState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = SplashRoute
    ) {
        composable<SplashRoute> {
            SplashScreen(
                startupState = startupState,
                onNavigateToAuth = {
                    navController.navigate(AuthRoute(isLinkingGuest = false)) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onNavigateToHeroCreation = {
                    navController.navigate(HeroCreationRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onNavigateToMainApp = {
                    navController.navigate(MainAppRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<AuthRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AuthRoute>()
            AuthScreen(
                isLinkingGuest = route.isLinkingGuest,
                onNavigateToHeroCreation = {
                    navController.navigate(HeroCreationRoute) {
                        popUpTo(AuthRoute::class) { inclusive = true }
                    }
                },
                onNavigateToMainApp = {
                    navController.navigate(MainAppRoute) {
                        popUpTo(AuthRoute::class) { inclusive = true }
                    }
                },
                onBack = if (route.isLinkingGuest) {
                    { navController.popBackStack() }
                } else {
                    null
                }
            )
        }

        composable<HeroCreationRoute> {
            HeroCreationScreen(
                onHeroCreated = {
                    navController.navigate(MainAppRoute) {
                        popUpTo(HeroCreationRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<MainAppRoute> {
            MainShellScreen(
                onOpenLinkAccount = {
                    navController.navigate(AuthRoute(isLinkingGuest = true))
                },
                onSignedOut = {
                    navController.navigate(AuthRoute(isLinkingGuest = false)) {
                        popUpTo(MainAppRoute) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
private fun SplashScreen(
    startupState: StartupState,
    onNavigateToAuth: () -> Unit,
    onNavigateToHeroCreation: () -> Unit,
    onNavigateToMainApp: () -> Unit
) {
    LaunchedEffect(startupState) {
        when (startupState) {
            StartupState.Loading -> Unit
            StartupState.RequireAuth -> onNavigateToAuth()
            StartupState.RequireHeroCreation -> onNavigateToHeroCreation()
            StartupState.ReadyForMainApp -> onNavigateToMainApp()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrindlyTheme.colors.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_grindly_logo),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.size(92.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            color = GrindlyTheme.colors.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = GrindlyTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(28.dp))
        CircularProgressIndicator(
            modifier = Modifier.size(26.dp),
            strokeWidth = 2.5.dp,
            color = GrindlyTheme.colors.primaryAccent
        )
    }
}
