package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.model.player.PlayerStats
import com.staryo.campusmews.rule.username.UsernameFormatProblem

data class ProfileUiState(
    val player: Player? = null,
    val stats: PlayerStats? = null,
    val problem: UsernameFormatProblem? = null,
    val busy: Boolean = false,
    val failure: Failure? = null,
    val confirmingDelete: Boolean = false,
)
