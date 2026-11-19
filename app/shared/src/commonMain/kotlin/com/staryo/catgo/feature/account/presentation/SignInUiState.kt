package com.staryo.catgo.feature.account.presentation

import com.staryo.catgo.common.network.Failure

data class SignInUiState(
    val busy: Boolean = false,
    val failure: Failure? = null,
)
