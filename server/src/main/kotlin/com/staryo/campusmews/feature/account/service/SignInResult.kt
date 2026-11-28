package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.model.player.Player

sealed interface SignInResult {
    data class SignedIn(val accessToken: String, val player: Player) : SignInResult
    data class NeedsUsername(val signupToken: String) : SignInResult
}
