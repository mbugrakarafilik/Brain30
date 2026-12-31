package com.brain30.app.ui.game

import androidx.compose.runtime.Composable
import com.brain30.app.play.PlayState
import com.brain30.app.presentation.DayPlayViewModel
import com.brain30.app.ui.game.pairmatch.PairMatchScreen
import com.brain30.app.ui.game.speedmath.SpeedMathScreen
import com.brain30.app.ui.game.squarefill.SquareFillScreen
import com.brain30.app.ui.game.wordrush.WordRushScreen

@Composable
fun DayPlayScreen(
    play: PlayState,
    viewModel: DayPlayViewModel,
    onBackClick: () -> Unit
) {
    play.speedMath?.let { game ->
        SpeedMathScreen(
            state = game,
            onOptionClick = viewModel::submitAnswer,
            onContinueClick = viewModel::continueToNextGame,
            onBackClick = onBackClick
        )
    }
    play.squareFill?.let { game ->
        SquareFillScreen(
            state = game,
            onCellClick = viewModel::selectCell,
            onKeyPress = { char -> viewModel.inputLetter(char.toString()) },
            onDeletePress = viewModel::deleteLetter,
            onContinueClick = viewModel::continueToNextGame,
            onBackClick = onBackClick
        )
    }
    play.wordRush?.let { game ->
        WordRushScreen(
            state = game,
            onLetterSelect = { tile -> viewModel.pickTile(tile.id) },
            onLetterRemove = { tile -> viewModel.returnTile(tile.id) },
            onShuffle = viewModel::shuffleTiles,
            onClear = viewModel::clearTiles,
            onContinueClick = viewModel::continueToNextGame,
            onBackClick = onBackClick
        )
    }
    play.pairMatch?.let { game ->
        PairMatchScreen(
            state = game,
            onCardClick = viewModel::flipCard,
            onContinueClick = viewModel::continueToNextGame,
            onBackClick = onBackClick
        )
    }
}
