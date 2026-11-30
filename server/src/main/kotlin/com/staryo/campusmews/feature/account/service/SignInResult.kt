package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.model.player.Me

sealed interface SignInResult {
    data class SignedIn(val accessToken: String, val me: Me) : SignInResult
    data class NeedsUsername(val signupToken: String) : SignInResult
}
