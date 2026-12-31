package com.brain30.app.game.squarefill

import com.brain30.app.content.GeneratedContentProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SquareFillEngineTest {

    private val content = GeneratedContentProvider().getContent("2026-12", 31)

    @Test
    fun testStartNewGame() {
        val engine = SquareFillEngine()
        val state = engine.startNewGame(content.crosswordWords)

        assertEquals(SquareFillStatus.PLAYING, state.status)
        assertEquals(10, state.rows)
        assertEquals(10, state.cols)
        assertEquals(6, state.totalWords)
        assertNotNull(state.selectedRow)
        assertNotNull(state.selectedCol)
    }

    @Test
    fun testWordCorrectnessLockingAndScoring() {
        val engine = SquareFillEngine()
        engine.startNewGame(content.crosswordWords)

        val firstWord = engine.state.words.first()
        val coords = (0 until firstWord.word.length).map { i ->
            val r = if (firstWord.isHorizontal) firstWord.startRow else firstWord.startRow + i
            val c = if (firstWord.isHorizontal) firstWord.startCol + i else firstWord.startCol
            Pair(r, c)
        }

        for (i in firstWord.word.indices) {
            val (r, c) = coords[i]
            val cell = engine.state.grid[r][c]
            if (cell.isEditable) {
                engine.selectCell(r, c)
                engine.inputLetter(cell.targetChar!!)
            }
        }

        assertTrue(engine.state.completedWordIds.contains(firstWord.id))
        assertTrue(engine.state.score >= 100)

        for ((r, c) in coords) {
            val cell = engine.state.grid[r][c]
            assertTrue(cell.isLocked, "Correct word cell at ($r, $c) should be locked/disabled")
            assertTrue(cell.isCorrectInWord, "Correct word cell at ($r, $c) should be marked correct")
        }
    }

    @Test
    fun testWrongWordNoRedHighlightAndRetainsLettersAndEditable() {
        val engine = SquareFillEngine()
        engine.startNewGame(content.crosswordWords)

        val firstWord = engine.state.words.first()
        val coords = (0 until firstWord.word.length).map { i ->
            val r = if (firstWord.isHorizontal) firstWord.startRow else firstWord.startRow + i
            val c = if (firstWord.isHorizontal) firstWord.startCol + i else firstWord.startCol
            Pair(r, c)
        }

        for (i in firstWord.word.indices) {
            val (r, c) = coords[i]
            val cell = engine.state.grid[r][c]
            if (cell.isEditable) {
                engine.selectCell(r, c)
                engine.inputLetter('Z')
            }
        }

        assertFalse(engine.state.completedWordIds.contains(firstWord.id))

        val editableCoords = coords.filter { (r, c) -> !engine.state.grid[r][c].isPreFilled }
        val (testR, testC) = editableCoords.first()
        val cell = engine.state.grid[testR][testC]

        assertEquals('Z', cell.userChar, "User typed letter 'Z' should remain")
        assertFalse(cell.isWrongInWord, "No red highlight when wrong as requested")
        assertFalse(cell.isLocked, "Wrong cell must NOT be locked so user can edit it")
    }

    @Test
    fun testBackspaceRetreatsFocusInWord() {
        val engine = SquareFillEngine()
        engine.startNewGame(content.crosswordWords)

        val firstWord = engine.state.words.first()
        val editableCoords = (0 until firstWord.word.length).map { i ->
            val r = if (firstWord.isHorizontal) firstWord.startRow else firstWord.startRow + i
            val c = if (firstWord.isHorizontal) firstWord.startCol + i else firstWord.startCol
            Pair(r, c)
        }.filter { (r, c) -> engine.state.grid[r][c].isEditable }

        if (editableCoords.size >= 2) {
            val (r1, c1) = editableCoords[0]
            val (r2, c2) = editableCoords[1]

            engine.selectCell(r1, c1)
            engine.inputLetter('A')
            assertEquals(r2, engine.state.selectedRow)
            assertEquals(c2, engine.state.selectedCol)

            engine.deleteLetter()
            assertEquals(r1, engine.state.selectedRow)
            assertEquals(c1, engine.state.selectedCol)
        }
    }
}
