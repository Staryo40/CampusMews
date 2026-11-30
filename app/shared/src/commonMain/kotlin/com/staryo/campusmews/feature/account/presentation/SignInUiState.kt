package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.model.player.Player

data class SignInUiState(
    // the button that was tapped, until it answers
    val busy: SignInProvider? = null,
    // local mode: asking who to be
    val choosing: Boolean = false,
    val samplePlayer: Player? = null,
)
