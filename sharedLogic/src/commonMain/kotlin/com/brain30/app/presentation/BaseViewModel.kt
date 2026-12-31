package com.brain30.app.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Ortak ViewModel'lerin tabanı. Kalıp: ekran [StateFlow] tipindeki `state`'i çizer,
 * kullanıcı hareketlerini fonksiyon çağırarak bildirir.
 * [scope] ViewModel kapanınca iptal edilir.
 */
abstract class BaseViewModel(protected val scope: CoroutineScope) : ViewModel(scope) {

    /** Ekran dinlemeyi bırakınca kaynak akışı durdurur; kısa süre ekran döndürme içindir. */
    protected fun <T> Flow<T>.asState(initial: T): StateFlow<T> =
        stateIn(scope, SharingStarted.WhileSubscribed(5000L), initial)
}
