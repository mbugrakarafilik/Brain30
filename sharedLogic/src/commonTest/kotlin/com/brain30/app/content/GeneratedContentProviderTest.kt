package com.brain30.app.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GeneratedContentProviderTest {

    @Test
    fun sameDateGivesSameContentToEveryone() {
        assertEquals(
            GeneratedContentProvider().getContent("2026-12", 31),
            GeneratedContentProvider().getContent("2026-12", 31)
        )
    }

    @Test
    fun differentDaysAndMonthsDiffer() {
        val provider = GeneratedContentProvider()
        val base = provider.getContent("2026-12", 1)
        assertNotEquals(base.mathQuestions, provider.getContent("2026-12", 2).mathQuestions)
        assertNotEquals(base.mathQuestions, provider.getContent("2027-01", 1).mathQuestions)
    }

    /** Bilinen SplitMix64 çıktısı (seed 0: e220a8397b1dcdaf). Değişirse herkesin soruları değişir. */
    @Test
    fun randomSequenceIsFixed() {
        assertEquals(0xE220A839u.toInt(), StableRandom(0).nextBits(32))
    }

    @Test
    fun everyDayOfMonthIsValid() {
        val provider = GeneratedContentProvider()
        for (day in 1..31) {
            val content = provider.getContent("2026-12", day)
            assertEquals(15, content.mathQuestions.size)
            assertEquals(5, content.rushWords.map { it.targetWord }.toSet().size)
            assertEquals(16, content.cards.map { it.id }.toSet().size)

            // Kesişen kelimeler aynı harfte buluşmalı ve ızgaraya sığmalı.
            val letters = mutableMapOf<Pair<Int, Int>, Char>()
            for (word in content.crosswordWords) {
                word.word.forEachIndexed { i, char ->
                    val row = word.startRow + if (word.isHorizontal) 0 else i
                    val col = word.startCol + if (word.isHorizontal) i else 0
                    assertTrue(row in 0..9 && col in 0..9, "${word.word} taşıyor")
                    assertEquals(char, letters.getOrPut(row to col) { char }, "${word.word} çakışıyor")
                }
            }
        }
    }
}
