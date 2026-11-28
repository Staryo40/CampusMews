package com.staryo.campusmews.common.session

internal class InMemoryTokenStorage : TokenStorage {
    private var token: String? = null

    override fun read(): String? = token

    override fun write(token: String) {
        this.token = token
    }

    override fun clear() {
        token = null
    }
}
