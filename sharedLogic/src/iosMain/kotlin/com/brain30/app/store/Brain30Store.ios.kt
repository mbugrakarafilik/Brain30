package com.brain30.app.store

import com.brain30.app.profile.PlayerProfileRepository
import com.brain30.app.storage.createIosDataStore
import kotlinx.coroutines.MainScope

/** Uygulama boyunca yalnızca bir kez çağrılmalıdır. */
fun createIosStore(): Brain30Store =
    Brain30Store(
        repository = PlayerProfileRepository(createIosDataStore()),
        scope = MainScope()
    )
