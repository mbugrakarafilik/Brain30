package com.brain30.app.time

import com.brain30.app.engine.SeasonEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate

interface TimeProvider {
    fun nowMs(): Long
    fun today(): LocalDate
}

class SystemTimeProvider : TimeProvider {
    override fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()
    override fun today(): LocalDate = SeasonEngine.getCurrentToday()
}

/** Bugünün tarihi; gece yarısı geçilince yeni günü yayınlar. */
fun TimeProvider.todayFlow(): Flow<LocalDate> = flow {
    while (true) {
        emit(today())
        delay(1000L)
    }
}.distinctUntilChanged()
