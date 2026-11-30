package com.staryo.campusmews.common.session

import com.staryo.campusmews.model.player.Player
import kotlin.uuid.Uuid

sealed interface SessionState {
    data object Restoring : SessionState
    data object Guest : SessionState
    data class NeedsUsername(val signupToken: String, val playerId: Uuid) : SessionState
    // providers: the logins this account uses ("google", "github", "mock")
    data class SignedIn(val player: Player, val providers: List<String> = emptyList()) : SessionState
    data object Offline : SessionState
    data object Unreachable : SessionState
    data object TooOld : SessionState
}
