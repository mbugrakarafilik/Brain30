package com.brain30.app.content

import kotlin.random.Random

/**
 * SplitMix64. Kotlin, Random(seed) algoritmasının sürümler arasında aynı kalacağını
 * garanti etmediği için günlük içerik kendi üretecimizi kullanır.
 */
internal class StableRandom(seed: Long) : Random() {
    private var state = seed

    override fun nextBits(bitCount: Int): Int {
        state += 0x9E3779B97F4A7C15uL.toLong()
        var z = state
        z = (z xor (z ushr 30)) * 0xBF58476D1CE4E5B9uL.toLong()
        z = (z xor (z ushr 27)) * 0x94D049BB133111EBuL.toLong()
        z = z xor (z ushr 31)
        return if (bitCount == 0) 0 else (z ushr 32).toInt() ushr (32 - bitCount)
    }
}
