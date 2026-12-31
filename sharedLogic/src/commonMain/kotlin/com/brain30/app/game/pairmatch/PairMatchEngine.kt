package com.brain30.app.game.pairmatch

import com.brain30.app.engine.GameAction
import com.brain30.app.engine.GameEngine

data class CardItem(
    val id: Int,
    val pairId: Int,
    val emoji: String,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

enum class PairMatchStatus {
    IDLE,
    PLAYING,
    FINISHED
}

data class PairMatchState(
    val cards: List<CardItem> = emptyList(),
    val firstFlippedCardId: Int? = null,
    val secondFlippedCardId: Int? = null,
    val matchedPairsCount: Int = 0,
    val totalPairs: Int = 8,
    val movesCount: Int = 0,
    val score: Int = 0,
    val timeElapsedSeconds: Int = 0,
    val isProcessingMismatch: Boolean = false,
    val status: PairMatchStatus = PairMatchStatus.IDLE
) {
    val isComplete: Boolean
        get() = matchedPairsCount == totalPairs
}

class PairMatchEngine : GameEngine {
    var state: PairMatchState = PairMatchState()
        private set

    fun startNewGame(cards: List<CardItem>): PairMatchState {
        state = PairMatchState(
            cards = cards,
            firstFlippedCardId = null,
            secondFlippedCardId = null,
            matchedPairsCount = 0,
            totalPairs = cards.size / 2,
            movesCount = 0,
            score = 0,
            timeElapsedSeconds = 0,
            isProcessingMismatch = false,
            status = PairMatchStatus.PLAYING
        )
        return state
    }

    fun onCardClick(cardId: Int): PairMatchState {
        if (state.status != PairMatchStatus.PLAYING) return state
        if (state.isProcessingMismatch) return state

        val card = state.cards.firstOrNull { it.id == cardId } ?: return state
        if (card.isFaceUp || card.isMatched) return state

        if (state.firstFlippedCardId == null) {
            // First card flipped
            val updatedCards = state.cards.map {
                if (it.id == cardId) it.copy(isFaceUp = true) else it
            }
            state = state.copy(
                cards = updatedCards,
                firstFlippedCardId = cardId
            )
        } else if (state.secondFlippedCardId == null && state.firstFlippedCardId != cardId) {
            // Second card flipped
            val firstCard = state.cards.first { it.id == state.firstFlippedCardId }
            val secondCard = card
            val isMatch = firstCard.pairId == secondCard.pairId

            val newMoves = state.movesCount + 1

            if (isMatch) {
                val updatedCards = state.cards.map {
                    if (it.id == firstCard.id || it.id == secondCard.id) {
                        it.copy(isFaceUp = true, isMatched = true)
                    } else it
                }
                val newMatchedCount = state.matchedPairsCount + 1
                val points = 100 + maxOf(0, 50 - state.timeElapsedSeconds)
                val newScore = state.score + points
                val isFinished = newMatchedCount >= state.totalPairs

                state = state.copy(
                    cards = updatedCards,
                    firstFlippedCardId = null,
                    secondFlippedCardId = null,
                    matchedPairsCount = newMatchedCount,
                    movesCount = newMoves,
                    score = newScore,
                    status = if (isFinished) PairMatchStatus.FINISHED else PairMatchStatus.PLAYING
                )
            } else {
                val updatedCards = state.cards.map {
                    if (it.id == cardId) it.copy(isFaceUp = true) else it
                }
                state = state.copy(
                    cards = updatedCards,
                    secondFlippedCardId = cardId,
                    movesCount = newMoves,
                    isProcessingMismatch = true
                )
            }
        }

        return state
    }

    fun clearMismatch(): PairMatchState {
        if (!state.isProcessingMismatch) return state

        val updatedCards = state.cards.map {
            if (!it.isMatched) it.copy(isFaceUp = false) else it
        }

        state = state.copy(
            cards = updatedCards,
            firstFlippedCardId = null,
            secondFlippedCardId = null,
            isProcessingMismatch = false
        )
        return state
    }

    override val isFinished: Boolean
        get() = state.status == PairMatchStatus.FINISHED

    override val currentScore: Int
        get() = state.score

    override fun updateElapsed(seconds: Int) {
        if (state.status == PairMatchStatus.PLAYING && seconds > state.timeElapsedSeconds) {
            state = state.copy(timeElapsedSeconds = seconds)
        }
    }

    override fun perform(action: GameAction): Boolean {
        val before = state
        when (action) {
            is GameAction.FlipCard -> onCardClick(action.cardId)
            else -> Unit
        }
        return state !== before
    }
}
