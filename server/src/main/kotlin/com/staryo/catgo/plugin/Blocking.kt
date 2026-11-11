package com.staryo.catgo.plugin

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun <T> blocking(block: () -> T): T {
    return withContext(Dispatchers.IO) {
        block()
    }
}