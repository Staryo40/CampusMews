package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.rule.username.UsernameFormatProblem

data class UsernameUiState(
    val username: String = "",
    val problem: UsernameFormatProblem? = null,
    val busy: Boolean = false,
    val failure: Failure? = null,
)
