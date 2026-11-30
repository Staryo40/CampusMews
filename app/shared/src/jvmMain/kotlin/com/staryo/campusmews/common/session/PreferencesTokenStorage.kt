package com.staryo.campusmews.common.session

import java.util.prefs.Preferences

private const val TOKEN_KEY = "access_token"

class PreferencesTokenStorage(
    private val node: Preferences = Preferences.userRoot().node("itbcatproject"),
    private val key: String = TOKEN_KEY,
) : TokenStorage {
    override fun read(): String? = node.get(key, null)

    override fun write(token: String) {
        node.put(key, token)
    }

    override fun clear() {
        node.remove(key)
    }
}
