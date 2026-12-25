package com.brain30.app.game.pairmatch

import kotlin.random.Random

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

class PairMatchEngine(
    private val random: Random
) {
    constructor() : this(Random)
    var state: PairMatchState = PairMatchState()
        private set

    private val EMOJI_PAIRS = listOf(
        "🧠", "💡", "🧩", "🚀",
        "🎯", "🏆", "⭐", "🔮"
    )

    fun startNewGame(): PairMatchState {
        val pairsCount = 8
        val selectedEmojis = EMOJI_PAIRS.take(pairsCount)

        val cardList = mutableListOf<CardItem>()
        var idCounter = 1

        selectedEmojis.forEachIndexed { pairIndex, emoji ->
            cardList.add(CardItem(id = idCounter++, pairId = pairIndex, emoji = emoji))
            cardList.add(CardItem(id = idCounter++, pairId = pairIndex, emoji = emoji))
        }

        val shuffledCards = cardList.shuffled(random)

        state = PairMatchState(
            cards = shuffledCards,
            firstFlippedCardId = null,
            secondFlippedCardId = null,
            matchedPairsCount = 0,
            totalPairs = pairsCount,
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

    fun onTickSecond(): PairMatchState {
        if (state.status == PairMatchStatus.PLAYING) {
            state = state.copy(timeElapsedSeconds = state.timeElapsedSeconds + 1)
        }
        return state
    }
}
