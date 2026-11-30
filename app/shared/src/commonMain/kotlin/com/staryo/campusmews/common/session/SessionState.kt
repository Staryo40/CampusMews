package com.staryo.campusmews.common.session

import com.staryo.campusmews.model.player.Player

sealed interface SessionState {
    data object Restoring : SessionState
    data object Guest : SessionState
    data class NeedsUsername(val signupToken: String) : SessionState
    // providers: the logins this account uses ("google", "github", "mock")
    data class SignedIn(val player: Player, val providers: List<String> = emptyList()) : SessionState
    data object Offline : SessionState
    data object Unreachable : SessionState
    data object TooOld : SessionState
}
