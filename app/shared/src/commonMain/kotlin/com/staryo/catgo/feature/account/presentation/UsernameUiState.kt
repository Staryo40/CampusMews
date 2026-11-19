package com.staryo.catgo.feature.account.presentation

import com.staryo.catgo.common.network.Failure
import com.staryo.catgo.rule.username.UsernameFormatProblem

data class UsernameUiState(
    val username: String = "",
    val problem: UsernameFormatProblem? = null,
    val busy: Boolean = false,
    val failure: Failure? = null,
)
