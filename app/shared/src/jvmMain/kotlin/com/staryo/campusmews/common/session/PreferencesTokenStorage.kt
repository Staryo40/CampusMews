package com.staryo.campusmews.common.session

import java.util.prefs.Preferences

private const val TOKEN_KEY = "access_token"

class PreferencesTokenStorage(
    private val node: Preferences = Preferences.userRoot().node("itbcatproject"),
) : TokenStorage {
    override fun read(): String? = node.get(TOKEN_KEY, null)

    override fun write(token: String) {
        node.put(TOKEN_KEY, token)
    }

    override fun clear() {
        node.remove(TOKEN_KEY)
    }
}
