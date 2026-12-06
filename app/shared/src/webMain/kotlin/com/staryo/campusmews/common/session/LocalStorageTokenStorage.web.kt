package com.staryo.campusmews.common.session

private const val TOKEN_KEY = "itbcatproject.accessToken"

class LocalStorageTokenStorage(
    private val key: String = TOKEN_KEY,
) : TokenStorage {
    override fun read(): String? = getItem(key)

    override fun write(token: String) {
        setItem(key, token)
    }

    override fun clear() {
        removeItem(key)
    }
}

private fun getItem(key: String): String? = js("localStorage.getItem(key)")

private fun setItem(
    key: String,
    value: String,
): Unit = js("localStorage.setItem(key, value)")

private fun removeItem(key: String): Unit = js("localStorage.removeItem(key)")
