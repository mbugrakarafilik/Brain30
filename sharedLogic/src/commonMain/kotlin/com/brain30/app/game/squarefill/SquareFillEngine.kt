package com.brain30.app.game.squarefill

import kotlin.random.Random

data class CrosswordCell(
    val row: Int,
    val col: Int,
    val targetChar: Char?,
    val preFilledChar: Char? = null,
    val userChar: Char? = null,
    val isBlocked: Boolean = (targetChar == null),
    val isLocked: Boolean = false,
    val isWrongInWord: Boolean = false,
    val isCorrectInWord: Boolean = false
) {
    val displayChar: Char?
        get() = preFilledChar ?: userChar

    val displayText: String?
        get() = displayChar?.toString()

    val isPreFilled: Boolean
        get() = preFilledChar != null

    val isEditable: Boolean
        get() = !isBlocked && !isPreFilled && !isLocked

    val isCorrect: Boolean
        get() = isBlocked || (targetChar != null && displayChar == targetChar)
}

enum class SquareFillStatus {
    IDLE,
    PLAYING,
    FINISHED
}

data class WordPlacement(
    val id: Int,
    val word: String,
    val clue: String,
    val startRow: Int,
    val startCol: Int,
    val isHorizontal: Boolean
)

data class SquareFillState(
    val rows: Int = 10,
    val cols: Int = 10,
    val grid: List<List<CrosswordCell>> = emptyList(),
    val words: List<WordPlacement> = emptyList(),
    val completedWordIds: Set<Int> = emptySet(),
    val selectedRow: Int? = null,
    val selectedCol: Int? = null,
    val activeWordId: Int? = null,
    val activeTypingIsHorizontal: Boolean = true,
    val activeClue: String? = null,
    val totalWords: Int = 6,
    val score: Int = 0,
    val timeElapsedSeconds: Int = 0,
    val status: SquareFillStatus = SquareFillStatus.IDLE
) {
    val isComplete: Boolean
        get() = completedWordIds.size == totalWords || grid.flatten().all { it.isCorrect }

    fun getCell(row: Int, col: Int): CrosswordCell? =
        grid.getOrNull(row)?.getOrNull(col)

    fun isCellSelected(row: Int, col: Int): Boolean =
        selectedRow == row && selectedCol == col
}

class SquareFillEngine(
    private val random: Random
) {
    constructor() : this(Random)
    var state: SquareFillState = SquareFillState()
        private set

    fun startNewGame(): SquareFillState {
        val puzzlePreset = getRandomPuzzlePreset()
        val grid = buildGridFromPreset(puzzlePreset)

        var firstEditableR: Int? = null
        var firstEditableC: Int? = null
        outer@ for (r in grid.indices) {
            for (c in grid[r].indices) {
                val cell = grid[r][c]
                if (cell.isEditable) {
                    firstEditableR = r
                    firstEditableC = c
                    break@outer
                }
            }
        }

        state = SquareFillState(
            rows = 10,
            cols = 10,
            grid = grid,
            words = puzzlePreset,
            completedWordIds = emptySet(),
            selectedRow = firstEditableR,
            selectedCol = firstEditableC,
            activeWordId = null,
            activeTypingIsHorizontal = true,
            activeClue = null,
            totalWords = puzzlePreset.size,
            score = 0,
            timeElapsedSeconds = 0,
            status = SquareFillStatus.PLAYING
        )

        if (firstEditableR != null && firstEditableC != null) {
            updateActiveWordAndClue(firstEditableR, firstEditableC, preferHorizontal = true)
        }

        evaluateWordStatuses()
        return state
    }

    fun selectCell(row: Int, col: Int): SquareFillState {
        if (state.status != SquareFillStatus.PLAYING) return state
        val cell = state.grid.getOrNull(row)?.getOrNull(col) ?: return state

        if (cell.isEditable) {
            val toggleOrientation = (state.selectedRow == row && state.selectedCol == col)
            val preferHorizontal = if (toggleOrientation) !state.activeTypingIsHorizontal else state.activeTypingIsHorizontal

            state = state.copy(selectedRow = row, selectedCol = col)
            updateActiveWordAndClue(row, col, preferHorizontal = preferHorizontal)
        }
        return state
    }

    fun inputLetterText(text: String): SquareFillState {
        val ch = text.firstOrNull() ?: return state
        return inputLetter(ch)
    }

    fun inputLetter(char: Char): SquareFillState {
        if (state.status != SquareFillStatus.PLAYING) return state
        val r = state.selectedRow ?: return state
        val c = state.selectedCol ?: return state

        val cell = state.grid[r][c]
        if (!cell.isEditable) return state

        val uppercaseChar = char.uppercaseChar()
        val updatedGrid = state.grid.map { rowList ->
            rowList.map { item ->
                if (item.row == r && item.col == c) {
                    item.copy(userChar = uppercaseChar)
                } else {
                    item
                }
            }
        }

        state = state.copy(grid = updatedGrid)
        evaluateWordStatuses()

        if (state.isComplete) {
            val speedBonus = maxOf(0, 300 - state.timeElapsedSeconds * 5)
            val totalScore = state.score + speedBonus
            state = state.copy(
                score = totalScore,
                status = SquareFillStatus.FINISHED
            )
        } else {
            advanceFocusInActiveWord(r, c)
        }

        return state
    }

    fun deleteLetter(): SquareFillState {
        if (state.status != SquareFillStatus.PLAYING) return state
        val r = state.selectedRow ?: return state
        val c = state.selectedCol ?: return state

        val cell = state.grid[r][c]
        if (!cell.isEditable) return state

        if (cell.userChar != null) {
            val updatedGrid = state.grid.map { rowList ->
                rowList.map { item ->
                    if (item.row == r && item.col == c) {
                        item.copy(userChar = null)
                    } else {
                        item
                    }
                }
            }
            state = state.copy(grid = updatedGrid)
            evaluateWordStatuses()
            retreatFocusInActiveWord(r, c)
        } else {
            retreatFocusInActiveWord(r, c)
            val prevR = state.selectedRow ?: return state
            val prevC = state.selectedCol ?: return state
            if (prevR != r || prevC != c) {
                val prevCell = state.grid[prevR][prevC]
                if (prevCell.isEditable && prevCell.userChar != null) {
                    val updatedGrid = state.grid.map { rowList ->
                        rowList.map { item ->
                            if (item.row == prevR && item.col == prevC) {
                                item.copy(userChar = null)
                            } else {
                                item
                            }
                        }
                    }
                    state = state.copy(grid = updatedGrid)
                    evaluateWordStatuses()
                }
            }
        }

        return state
    }

    fun onTickSecond(): SquareFillState {
        if (state.status == SquareFillStatus.PLAYING) {
            state = state.copy(timeElapsedSeconds = state.timeElapsedSeconds + 1)
        }
        return state
    }

    private fun updateActiveWordAndClue(row: Int, col: Int, preferHorizontal: Boolean) {
        val matchingWords = state.words.filter { w ->
            if (w.isHorizontal) {
                w.startRow == row && col in w.startCol until (w.startCol + w.word.length)
            } else {
                w.startCol == col && row in w.startRow until (w.startRow + w.word.length)
            }
        }

        val chosenWord = matchingWords.firstOrNull { it.isHorizontal == preferHorizontal }
            ?: matchingWords.firstOrNull()

        if (chosenWord != null) {
            state = state.copy(
                activeWordId = chosenWord.id,
                activeClue = chosenWord.clue,
                activeTypingIsHorizontal = chosenWord.isHorizontal
            )
        }
    }

    private fun advanceFocusInActiveWord(currentRow: Int, currentCol: Int) {
        val activeWord = state.words.firstOrNull { it.id == state.activeWordId }

        if (activeWord != null) {
            val coordsInWord = (0 until activeWord.word.length).map { i ->
                val r = if (activeWord.isHorizontal) activeWord.startRow else activeWord.startRow + i
                val c = if (activeWord.isHorizontal) activeWord.startCol + i else activeWord.startCol
                Pair(r, c)
            }

            val currentIndexInWord = coordsInWord.indexOf(Pair(currentRow, currentCol))
            if (currentIndexInWord != -1) {
                for (i in (currentIndexInWord + 1) until coordsInWord.size) {
                    val (r, c) = coordsInWord[i]
                    val cell = state.grid.getOrNull(r)?.getOrNull(c)
                    if (cell != null && cell.isEditable && cell.userChar == null) {
                        state = state.copy(selectedRow = r, selectedCol = c)
                        return
                    }
                }
            }
        }

        val incompleteWords = state.words.filter { !state.completedWordIds.contains(it.id) }
        for (w in incompleteWords) {
            for (i in w.word.indices) {
                val r = if (w.isHorizontal) w.startRow else w.startRow + i
                val c = if (w.isHorizontal) w.startCol + i else w.startCol
                val cell = state.grid.getOrNull(r)?.getOrNull(c)
                if (cell != null && cell.isEditable && cell.userChar == null) {
                    state = state.copy(
                        selectedRow = r,
                        selectedCol = c,
                        activeWordId = w.id,
                        activeClue = w.clue,
                        activeTypingIsHorizontal = w.isHorizontal
                    )
                    return
                }
            }
        }
    }

    private fun retreatFocusInActiveWord(currentRow: Int, currentCol: Int) {
        val activeWord = state.words.firstOrNull { it.id == state.activeWordId }

        if (activeWord != null) {
            val coordsInWord = (0 until activeWord.word.length).map { i ->
                val r = if (activeWord.isHorizontal) activeWord.startRow else activeWord.startRow + i
                val c = if (activeWord.isHorizontal) activeWord.startCol + i else activeWord.startCol
                Pair(r, c)
            }

            val currentIndexInWord = coordsInWord.indexOf(Pair(currentRow, currentCol))
            if (currentIndexInWord > 0) {
                for (i in (currentIndexInWord - 1) downTo 0) {
                    val (r, c) = coordsInWord[i]
                    val cell = state.grid.getOrNull(r)?.getOrNull(c)
                    if (cell != null && cell.isEditable) {
                        state = state.copy(selectedRow = r, selectedCol = c)
                        return
                    }
                }
            }
        }
    }

    private fun evaluateWordStatuses() {
        val currentGrid = state.grid
        val words = state.words
        if (words.isEmpty() || currentGrid.isEmpty()) return

        val newlyCompletedWordIds = mutableSetOf<Int>()
        newlyCompletedWordIds.addAll(state.completedWordIds)

        val correctCoords = mutableSetOf<Pair<Int, Int>>()
        var addedScore = 0

        for (placement in words) {
            val coords = (0 until placement.word.length).map { i ->
                val r = if (placement.isHorizontal) placement.startRow else placement.startRow + i
                val c = if (placement.isHorizontal) placement.startCol + i else placement.startCol
                Pair(r, c)
            }

            val cells = coords.mapNotNull { (r, c) -> currentGrid.getOrNull(r)?.getOrNull(c) }

            val allFilled = cells.all { it.displayChar != null }

            if (allFilled) {
                val isWordCorrect = cells.all { it.displayChar == it.targetChar }
                if (isWordCorrect) {
                    correctCoords.addAll(coords)
                    if (!newlyCompletedWordIds.contains(placement.id)) {
                        newlyCompletedWordIds.add(placement.id)
                        addedScore += 100
                    }
                }
            }
        }

        val updatedGrid = currentGrid.map { rowList ->
            rowList.map { cell ->
                if (cell.isBlocked) {
                    cell
                } else {
                    val coord = Pair(cell.row, cell.col)
                    val isCorrectInWord = correctCoords.contains(coord)
                    val isLocked = cell.isPreFilled || isCorrectInWord

                    cell.copy(
                        isLocked = isLocked,
                        isCorrectInWord = isCorrectInWord,
                        isWrongInWord = false // Removed red highlight on wrong words as requested!
                    )
                }
            }
        }

        state = state.copy(
            grid = updatedGrid,
            completedWordIds = newlyCompletedWordIds,
            score = state.score + addedScore
        )
    }

    private fun buildGridFromPreset(placements: List<WordPlacement>): List<List<CrosswordCell>> {
        val rows = 10
        val cols = 10
        val charMap = mutableMapOf<Pair<Int, Int>, Char>()

        for (placement in placements) {
            val word = placement.word
            for (i in word.indices) {
                val r = if (placement.isHorizontal) placement.startRow else placement.startRow + i
                val c = if (placement.isHorizontal) placement.startCol + i else placement.startCol
                charMap[Pair(r, c)] = word[i]
            }
        }

        val preFilledCoords = mutableSetOf<Pair<Int, Int>>()
        for (placement in placements) {
            preFilledCoords.add(Pair(placement.startRow, placement.startCol))
        }

        return (0 until rows).map { r ->
            (0 until cols).map { c ->
                val targetChar = charMap[Pair(r, c)]
                if (targetChar != null) {
                    val isPreFilled = preFilledCoords.contains(Pair(r, c))
                    CrosswordCell(
                        row = r,
                        col = c,
                        targetChar = targetChar,
                        preFilledChar = if (isPreFilled) targetChar else null,
                        userChar = null,
                        isBlocked = false,
                        isLocked = isPreFilled
                    )
                } else {
                    CrosswordCell(
                        row = r,
                        col = c,
                        targetChar = null,
                        preFilledChar = null,
                        userChar = null,
                        isBlocked = true
                    )
                }
            }
        }
    }

    private fun getRandomPuzzlePreset(): List<WordPlacement> {
        val presets = listOf(
            listOf(
                WordPlacement(1, "SINAV", "💡 Okuldaki başarı testi", startRow = 1, startCol = 1, isHorizontal = true),
                WordPlacement(2, "NOKTA", "💡 Cümle sonundaki işaret", startRow = 1, startCol = 3, isHorizontal = false),
                WordPlacement(3, "KALEM", "💡 Yazı yazma aracı", startRow = 3, startCol = 3, isHorizontal = true),
                WordPlacement(4, "LIMON", "💡 Ekşi sarı narenciye", startRow = 3, startCol = 5, isHorizontal = false),
                WordPlacement(5, "MEYVE", "💡 Bitkisel tatlı yiyecek", startRow = 3, startCol = 7, isHorizontal = false),
                WordPlacement(6, "MAYA", "💡 Hamuru kabartan madde", startRow = 5, startCol = 5, isHorizontal = true)
            ),
            listOf(
                WordPlacement(1, "DÜNYA", "💡 Üzerinde yaşadığımız gezegen", startRow = 1, startCol = 1, isHorizontal = true),
                WordPlacement(2, "NEHİR", "💡 Akarsu, ırmak", startRow = 1, startCol = 3, isHorizontal = false),
                WordPlacement(3, "ANKARA", "💡 Türkiye'nin başkenti", startRow = 1, startCol = 5, isHorizontal = false),
                WordPlacement(4, "HAKEM", "💡 Maçı yöneten kişi", startRow = 3, startCol = 3, isHorizontal = true),
                WordPlacement(5, "MEYVE", "💡 Bitkisel tatlı yiyecek", startRow = 3, startCol = 7, isHorizontal = false),
                WordPlacement(6, "ROMAN", "💡 Uzun kurgusal edebi eser", startRow = 5, startCol = 3, isHorizontal = false)
            )
        )
        return presets[random.nextInt(presets.size)]
    }
}
