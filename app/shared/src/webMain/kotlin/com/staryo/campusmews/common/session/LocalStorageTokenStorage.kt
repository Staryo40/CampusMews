package com.staryo.campusmews.common.session

private const val TOKEN_KEY = "itbcatproject.accessToken"

class LocalStorageTokenStorage : TokenStorage {
    override fun read(): String? = getItem(TOKEN_KEY)

    override fun write(token: String) {
        setItem(TOKEN_KEY, token)
    }

    override fun clear() {
        removeItem(TOKEN_KEY)
    }
}

private fun getItem(key: String): String? = js("localStorage.getItem(key)")

private fun setItem(key: String, value: String): Unit = js("localStorage.setItem(key, value)")

private fun removeItem(key: String): Unit = js("localStorage.removeItem(key)")
