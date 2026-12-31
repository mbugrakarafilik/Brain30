package com.brain30.app.game.wordrush

import com.brain30.app.content.GeneratedContentProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WordRushEngineTest {

    private val content = GeneratedContentProvider().getContent("2026-12", 31)

    @Test
    fun testStartNewGame() {
        val engine = WordRushEngine()
        val state = engine.startNewGame(content.rushWords)

        assertEquals(WordRushStatus.PLAYING, state.status)
        assertEquals(5, state.words.size)
        assertEquals(0, state.currentWordIndex)
        assertEquals(0, state.score)
        assertNotNull(state.currentItem)
    }

    @Test
    fun testSelectingAndRemovingLetterTiles() {
        val engine = WordRushEngine()
        engine.startNewGame(content.rushWords)

        val firstAvailableTile = engine.state.availableLetters.first()
        engine.selectAvailableLetter(firstAvailableTile)

        assertEquals(1, engine.state.selectedLetters.size)
        assertEquals(firstAvailableTile, engine.state.selectedLetters.first())
        assertFalse(engine.state.availableLetters.contains(firstAvailableTile))

        // Remove letter back to available
        engine.removeSelectedLetter(firstAvailableTile)
        assertEquals(0, engine.state.selectedLetters.size)
        assertTrue(engine.state.availableLetters.contains(firstAvailableTile))
    }

    @Test
    fun testWordCompletionAndGameFinish() {
        val engine = WordRushEngine()
        engine.startNewGame(content.rushWords.take(3))

        for (i in 0 until 3) {
            val item = engine.state.currentItem!!
            val targetWord = item.targetWord

            // Select tiles in exact target order
            for (char in targetWord) {
                val tile = engine.state.availableLetters.first { it.char == char }
                engine.selectAvailableLetter(tile)
            }
        }

        assertEquals(3, engine.state.correctWordsCount)
        assertEquals(WordRushStatus.FINISHED, engine.state.status)
        assertTrue(engine.state.score >= 300)
    }
}
