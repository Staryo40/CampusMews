package com.staryo.campusmews.common.session

import com.staryo.campusmews.common.network.TokenSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TokenStore(
    private val storage: TokenStorage,
) : TokenSource {
    private val _token = MutableStateFlow(storage.read())
    val token: StateFlow<String?> = _token.asStateFlow()

    override fun current(): String? = _token.value

    fun save(token: String) {
        storage.write(token)
        _token.value = token
    }

    fun clear() {
        storage.clear()
        _token.value = null
    }
}
