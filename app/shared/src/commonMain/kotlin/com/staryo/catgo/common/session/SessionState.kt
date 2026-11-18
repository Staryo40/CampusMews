package com.staryo.catgo.common.session

import com.staryo.catgo.model.player.Player

sealed interface SessionState {
    data object Restoring : SessionState
    data object Guest : SessionState
    data class NeedsUsername(val signupToken: String) : SessionState
    data class SignedIn(val player: Player) : SessionState
    data object Offline : SessionState
}
