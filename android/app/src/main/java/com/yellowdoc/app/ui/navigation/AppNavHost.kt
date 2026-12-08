package com.yellowdoc.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yellowdoc.app.core.AppContainer
import com.yellowdoc.app.core.AuthState
import com.yellowdoc.app.data.model.AuthUser
import com.yellowdoc.app.ui.auth.AuthScreen
import com.yellowdoc.app.ui.chat.ChatScreen
import com.yellowdoc.app.ui.convert.ConvertScreen
import com.yellowdoc.app.ui.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val CONVERT = "convert"
    const val CHAT = "chat"
}

@Composable
fun AppNavHost(container: AppContainer) {
    val authState by container.authSession.state.collectAsStateWithLifecycle()
    LaunchedEffect(container) {
        container.authRepository.restoreSession()
    }

    when (val state = authState) {
        AuthState.Loading -> AuthLoadingScreen()
        AuthState.Unauthenticated -> AuthScreen(
            config = container.config,
            authRepository = container.authRepository,
        )
        is AuthState.VerificationError -> AuthScreen(
            config = container.config,
            authRepository = container.authRepository,
            verificationMessage = state.message,
            onRetryVerification = {
                container.authRepository.restoreSession()
            },
        )
        is AuthState.Authenticated -> AuthenticatedNavHost(
            container = container,
            user = state.user,
        )
    }
}

@Composable
private fun AuthLoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
            text = "Checking your sign-in…",
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun AuthenticatedNavHost(container: AppContainer, user: AuthUser) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            fadeIn(tween(420, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.88f,
                    transformOrigin = TransformOrigin.Center,
                    animationSpec = tween(420, easing = FastOutSlowInEasing),
                ) +
                slideInVertically(
                    animationSpec = tween(420, easing = FastOutSlowInEasing),
                    initialOffsetY = { it / 12 },
                )
        },
        exitTransition = {
            fadeOut(tween(300, easing = FastOutSlowInEasing)) +
                scaleOut(
                    targetScale = 1.03f,
                    transformOrigin = TransformOrigin.Center,
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                ) +
                slideOutVertically(
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                    targetOffsetY = { -it / 24 },
                )
        },
        popEnterTransition = {
            fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 1.03f,
                    transformOrigin = TransformOrigin.Center,
                    animationSpec = tween(380, easing = FastOutSlowInEasing),
                ) +
                slideInVertically(
                    animationSpec = tween(380, easing = FastOutSlowInEasing),
                    initialOffsetY = { -it / 24 },
                )
        },
        popExitTransition = {
            fadeOut(tween(300, easing = FastOutSlowInEasing)) +
                scaleOut(
                    targetScale = 0.88f,
                    transformOrigin = TransformOrigin.Center,
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                ) +
                slideOutVertically(
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                    targetOffsetY = { it / 12 },
                )
        },
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                container = container,
                user = user,
                onLogout = container.authRepository::logout,
                onOpenConvert = { navController.navigate(Routes.CONVERT) },
                onOpenChat = { navController.navigate(Routes.CHAT) },
            )
        }
        composable(Routes.CONVERT) {
            ConvertScreen(
                container = container,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.CHAT) {
            ChatScreen(
                container = container,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
