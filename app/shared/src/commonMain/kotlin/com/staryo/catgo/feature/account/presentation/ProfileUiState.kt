package com.staryo.catgo.feature.account.presentation

import com.staryo.catgo.common.network.Failure
import com.staryo.catgo.model.player.Player
import com.staryo.catgo.model.player.PlayerStats
import com.staryo.catgo.rule.username.UsernameFormatProblem

data class ProfileUiState(
    val player: Player? = null,
    val stats: PlayerStats? = null,
    val problem: UsernameFormatProblem? = null,
    val busy: Boolean = false,
    val failure: Failure? = null,
    val confirmingDelete: Boolean = false,
)
