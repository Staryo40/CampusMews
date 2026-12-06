package com.staryo.campusmews.common.session

import android.content.Context

private const val PREFERENCES_NAME = "itbcatproject_session"
private const val TOKEN_KEY = "access_token"

class SharedPreferencesTokenStorage(
    context: Context,
    private val key: String = TOKEN_KEY,
) : TokenStorage {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun read(): String? = preferences.getString(key, null)

    override fun write(token: String) {
        preferences.edit().putString(key, token).apply()
    }

    override fun clear() {
        preferences.edit().remove(key).apply()
    }
}
