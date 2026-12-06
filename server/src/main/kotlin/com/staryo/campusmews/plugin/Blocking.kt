package com.staryo.campusmews.plugin

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun <T> blocking(block: () -> T): T =
    withContext(Dispatchers.IO) {
        block()
    }
