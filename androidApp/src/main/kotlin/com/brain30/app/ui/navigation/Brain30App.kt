package com.brain30.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.brain30.app.presentation.DashboardViewModel
import com.brain30.app.presentation.DayPlayViewModel
import com.brain30.app.presentation.OnboardingViewModel
import com.brain30.app.presentation.ProfileViewModel
import com.brain30.app.presentation.RootScreen
import com.brain30.app.presentation.RootViewModel
import com.brain30.app.ui.dashboard.DashboardScreen
import com.brain30.app.ui.game.DayPlayScreen
import com.brain30.app.ui.onboarding.OnboardingScreen
import com.brain30.app.ui.profile.ProfileScreen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun Brain30App(viewModel: RootViewModel = koinViewModel()) {
    val screen by viewModel.state.collectAsStateWithLifecycle()

    when (screen) {
        RootScreen.LOADING -> LoadingScreen()
        RootScreen.ONBOARDING -> OnboardingRoute()
        RootScreen.HOME -> HomeNavHost()
    }
}

private const val TRANSITION_MS = 200

private object Routes {
    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"
    const val SEASON_KEY = "seasonKey"
    const val DAY_NUMBER = "dayNumber"
    const val DAY_PLAY = "play/{$SEASON_KEY}/{$DAY_NUMBER}"

    fun dayPlay(seasonKey: String, dayNumber: Int) = "play/$seasonKey/$dayNumber"
}

@Composable
private fun HomeNavHost() {
    val navController = rememberNavController()
    // Hedefi belirli olduğu için üst üste çağrılsa da panelin gerisine gitmez.
    val backToDashboard: () -> Unit = { navController.popBackStack(Routes.DASHBOARD, inclusive = false) }

    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD,
        enterTransition = { fadeIn(tween(TRANSITION_MS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) }
    ) {
        composable(Routes.DASHBOARD) {
            DashboardRoute(
                onOpenDay = { seasonKey, dayNumber ->
                    navController.navigate(Routes.dayPlay(seasonKey, dayNumber)) { launchSingleTop = true }
                },
                onOpenProfile = {
                    navController.navigate(Routes.PROFILE) { launchSingleTop = true }
                }
            )
        }
        composable(Routes.PROFILE) {
            ProfileRoute(onClose = backToDashboard)
        }
        composable(
            route = Routes.DAY_PLAY,
            arguments = listOf(
                navArgument(Routes.SEASON_KEY) { type = NavType.StringType },
                navArgument(Routes.DAY_NUMBER) { type = NavType.IntType }
            )
        ) { entry ->
            val arguments = requireNotNull(entry.arguments)
            DayPlayRoute(
                seasonKey = requireNotNull(arguments.getString(Routes.SEASON_KEY)),
                dayNumber = arguments.getInt(Routes.DAY_NUMBER),
                onClose = backToDashboard
            )
        }
    }
}

@Composable
private fun OnboardingRoute(viewModel: OnboardingViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OnboardingScreen(
        state = state,
        onNameEdited = viewModel::onNameEdited,
        onStartClick = viewModel::submit
    )
}

@Composable
private fun DashboardRoute(
    onOpenDay: (seasonKey: String, dayNumber: Int) -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val season = state.season ?: return LoadingScreen()
    DashboardScreen(
        playerName = state.playerName,
        slogan = state.slogan,
        seasonState = season,
        onStartDayClick = { day -> onOpenDay(season.seasonKey, day.dayNumber) },
        onProfileClick = onOpenProfile
    )
}

@Composable
private fun ProfileRoute(
    onClose: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val season = state.season ?: return LoadingScreen()
    ProfileScreen(
        state = state,
        seasonState = season,
        onFormEdited = viewModel::onFormEdited,
        onSaveProfile = viewModel::save,
        onCloseClick = onClose
    )
}

@Composable
private fun DayPlayRoute(
    seasonKey: String,
    dayNumber: Int,
    onClose: () -> Unit,
    viewModel: DayPlayViewModel = koinViewModel { parametersOf(seasonKey, dayNumber) }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isClosed) {
        if (state.isClosed) onClose()
    }

    val play = state.play ?: return LoadingScreen()
    DayPlayScreen(play = play, viewModel = viewModel, onBackClick = onClose)
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}
