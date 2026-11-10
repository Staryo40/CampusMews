package com.staryo.catgo.feature.account.service

import com.staryo.catgo.model.player.Player

sealed interface SignInResult {
    data class SignedIn(val accessToken: String, val player: Player) : SignInResult
    data class NeedsUsername(val signupToken: String) : SignInResult
}
