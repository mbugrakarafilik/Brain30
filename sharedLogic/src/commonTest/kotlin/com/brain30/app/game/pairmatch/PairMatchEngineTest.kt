package com.brain30.app.game.pairmatch

import com.brain30.app.content.GeneratedContentProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PairMatchEngineTest {

    private val content = GeneratedContentProvider().getContent("2026-12", 31)

    @Test
    fun testStartNewGame() {
        val engine = PairMatchEngine()
        val state = engine.startNewGame(content.cards)

        assertEquals(PairMatchStatus.PLAYING, state.status)
        assertEquals(16, state.cards.size)
        assertEquals(8, state.totalPairs)
        assertEquals(0, state.matchedPairsCount)
        assertEquals(0, state.movesCount)
        assertTrue(state.cards.all { !it.isFaceUp && !it.isMatched })
    }

    @Test
    fun testMatchingPair() {
        val engine = PairMatchEngine()
        engine.startNewGame(content.cards)

        val card1 = engine.state.cards.first()
        val matchingCard = engine.state.cards.first { it.id != card1.id && it.pairId == card1.pairId }

        engine.onCardClick(card1.id)
        assertTrue(engine.state.cards.first { it.id == card1.id }.isFaceUp)

        engine.onCardClick(matchingCard.id)

        assertEquals(1, engine.state.matchedPairsCount)
        assertEquals(1, engine.state.movesCount)
        assertTrue(engine.state.score > 0)

        val updatedCard1 = engine.state.cards.first { it.id == card1.id }
        val updatedCard2 = engine.state.cards.first { it.id == matchingCard.id }
        assertTrue(updatedCard1.isMatched)
        assertTrue(updatedCard2.isMatched)
    }

    @Test
    fun testMismatchClearing() {
        val engine = PairMatchEngine()
        engine.startNewGame(content.cards)

        val card1 = engine.state.cards.first()
        val wrongCard = engine.state.cards.first { it.id != card1.id && it.pairId != card1.pairId }

        engine.onCardClick(card1.id)
        engine.onCardClick(wrongCard.id)

        assertTrue(engine.state.isProcessingMismatch)
        assertEquals(1, engine.state.movesCount)

        engine.clearMismatch()

        assertFalse(engine.state.isProcessingMismatch)
        val updated1 = engine.state.cards.first { it.id == card1.id }
        val updated2 = engine.state.cards.first { it.id == wrongCard.id }
        assertFalse(updated1.isFaceUp)
        assertFalse(updated2.isFaceUp)
    }

    @Test
    fun testGameCompletion() {
        val engine = PairMatchEngine()
        engine.startNewGame(content.cards)

        for (pairId in 0 until 8) {
            val pairCards = engine.state.cards.filter { it.pairId == pairId }
            engine.onCardClick(pairCards[0].id)
            engine.onCardClick(pairCards[1].id)
        }

        assertEquals(8, engine.state.matchedPairsCount)
        assertEquals(PairMatchStatus.FINISHED, engine.state.status)
        assertTrue(engine.state.score >= 800)
    }
}
