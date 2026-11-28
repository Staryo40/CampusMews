package com.staryo.campusmews.common.session

import android.content.Context

private const val PREFERENCES_NAME = "itbcatproject_session"
private const val TOKEN_KEY = "access_token"

class SharedPreferencesTokenStorage(context: Context) : TokenStorage {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun read(): String? = preferences.getString(TOKEN_KEY, null)

    override fun write(token: String) {
        preferences.edit().putString(TOKEN_KEY, token).apply()
    }

    override fun clear() {
        preferences.edit().remove(TOKEN_KEY).apply()
    }
}
