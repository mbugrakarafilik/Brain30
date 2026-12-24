package com.brain30.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brain30.app.engine.DaySummary
import com.brain30.app.engine.GameType
import com.brain30.app.ui.dashboard.DashboardScreen
import com.brain30.app.ui.game.pairmatch.PairMatchScreen
import com.brain30.app.ui.game.pairmatch.PairMatchViewModel
import com.brain30.app.ui.game.speedmath.SpeedMathScreen
import com.brain30.app.ui.game.speedmath.SpeedMathViewModel
import com.brain30.app.ui.game.squarefill.SquareFillScreen
import com.brain30.app.ui.game.squarefill.SquareFillViewModel
import com.brain30.app.ui.game.wordrush.WordRushScreen
import com.brain30.app.ui.game.wordrush.WordRushViewModel
import com.brain30.app.ui.onboarding.OnboardingScreen
import com.brain30.app.ui.theme.Brain30Theme
import com.brain30.app.ui.viewmodel.MainUiState
import com.brain30.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            Brain30Theme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                var activeGameDay by remember { mutableStateOf<DaySummary?>(null) }
                var currentGameType by remember { mutableStateOf(GameType.SPEED_MATH) }

                when (val state = uiState) {
                    is MainUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    is MainUiState.Onboarding -> {
                        OnboardingScreen(
                            initialName = state.defaultName,
                            onStartClick = { name ->
                                viewModel.savePlayerName(name)
                            }
                        )
                    }

                    is MainUiState.Dashboard -> {
                        val activeDay = activeGameDay
                        if (activeDay != null) {
                            when (currentGameType) {
                                GameType.SPEED_MATH -> {
                                    val speedMathVm: SpeedMathViewModel = viewModel()
                                    SpeedMathScreen(
                                        viewModel = speedMathVm,
                                        onGameFinished = { _, _ ->
                                            viewModel.markGameCompleted(activeDay.dayNumber, GameType.SPEED_MATH)
                                            currentGameType = GameType.SQUARE_FILL
                                        },
                                        onBackClick = {
                                            activeGameDay = null
                                            currentGameType = GameType.SPEED_MATH
                                        }
                                    )
                                }

                                GameType.SQUARE_FILL -> {
                                    val squareFillVm: SquareFillViewModel = viewModel()
                                    SquareFillScreen(
                                        viewModel = squareFillVm,
                                        onGameFinished = { _, _ ->
                                            viewModel.markGameCompleted(activeDay.dayNumber, GameType.SQUARE_FILL)
                                            currentGameType = GameType.WORD_RUSH
                                        },
                                        onBackClick = {
                                            activeGameDay = null
                                            currentGameType = GameType.SPEED_MATH
                                        }
                                    )
                                }

                                GameType.WORD_RUSH -> {
                                    val wordRushVm: WordRushViewModel = viewModel()
                                    WordRushScreen(
                                        viewModel = wordRushVm,
                                        onGameFinished = { _, _ ->
                                            viewModel.markGameCompleted(activeDay.dayNumber, GameType.WORD_RUSH)
                                            currentGameType = GameType.PAIR_MATCH
                                        },
                                        onBackClick = {
                                            activeGameDay = null
                                            currentGameType = GameType.SPEED_MATH
                                        }
                                    )
                                }

                                GameType.PAIR_MATCH -> {
                                    val pairMatchVm: PairMatchViewModel = viewModel()
                                    PairMatchScreen(
                                        viewModel = pairMatchVm,
                                        onGameFinished = { _, _ ->
                                            viewModel.markGameCompleted(activeDay.dayNumber, GameType.PAIR_MATCH)
                                            activeGameDay = null
                                            currentGameType = GameType.SPEED_MATH
                                        },
                                        onBackClick = {
                                            activeGameDay = null
                                            currentGameType = GameType.SPEED_MATH
                                        }
                                    )
                                }
                            }
                        } else {
                            DashboardScreen(
                                profile = state.profile,
                                seasonState = state.seasonState,
                                onStartDayClick = { daySummary ->
                                    activeGameDay = daySummary
                                    currentGameType = GameType.SPEED_MATH
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
