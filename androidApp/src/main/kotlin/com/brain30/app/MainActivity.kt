package com.brain30.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brain30.app.store.Brain30Store
import com.brain30.app.store.PlayState
import com.brain30.app.ui.dashboard.DashboardScreen
import com.brain30.app.ui.game.pairmatch.PairMatchScreen
import com.brain30.app.ui.game.speedmath.SpeedMathScreen
import com.brain30.app.ui.game.squarefill.SquareFillScreen
import com.brain30.app.ui.game.wordrush.WordRushScreen
import com.brain30.app.ui.onboarding.OnboardingScreen
import com.brain30.app.ui.profile.ProfileScreen
import com.brain30.app.ui.theme.Brain30Theme
import com.brain30.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            Brain30Theme {
                Brain30App(viewModel.store)
            }
        }
    }
}

@Composable
private fun Brain30App(store: Brain30Store) {
    val state by store.state.collectAsStateWithLifecycle()
    var isProfileOpen by rememberSaveable { mutableStateOf(false) }

    val season = state.season
    val play = state.play

    when {
        state.isLoading || season == null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        !state.profile.isOnboardingCompleted -> {
            OnboardingScreen(
                initialName = state.profile.name,
                onStartClick = store::savePlayerName
            )
        }

        play != null -> {
            BackHandler(onBack = store::closeDay)
            GameScreen(play = play, store = store)
        }

        isProfileOpen -> {
            BackHandler { isProfileOpen = false }
            ProfileScreen(
                profile = state.profile,
                seasonState = season,
                onSaveProfile = store::updateProfile,
                onCloseClick = { isProfileOpen = false }
            )
        }

        else -> {
            DashboardScreen(
                profile = state.profile,
                seasonState = season,
                onStartDayClick = { day -> store.openDay(day.dayNumber) },
                onProfileClick = { isProfileOpen = true }
            )
        }
    }
}

@Composable
private fun GameScreen(play: PlayState, store: Brain30Store) {
    play.speedMath?.let { game ->
        SpeedMathScreen(
            state = game,
            onOptionClick = store::submitAnswer,
            onContinueClick = store::continueToNextGame,
            onBackClick = store::closeDay
        )
    }
    play.squareFill?.let { game ->
        SquareFillScreen(
            state = game,
            onCellClick = store::selectCell,
            onKeyPress = { char -> store.inputLetter(char.toString()) },
            onDeletePress = store::deleteLetter,
            onContinueClick = store::continueToNextGame,
            onBackClick = store::closeDay
        )
    }
    play.wordRush?.let { game ->
        WordRushScreen(
            state = game,
            onLetterSelect = { tile -> store.pickTile(tile.id) },
            onLetterRemove = { tile -> store.returnTile(tile.id) },
            onShuffle = store::shuffleTiles,
            onClear = store::clearTiles,
            onContinueClick = store::continueToNextGame,
            onBackClick = store::closeDay
        )
    }
    play.pairMatch?.let { game ->
        PairMatchScreen(
            state = game,
            onCardClick = store::flipCard,
            onContinueClick = store::continueToNextGame,
            onBackClick = store::closeDay
        )
    }
}
