package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.Failure

data class SignInUiState(
    val busy: Boolean = false,
    val failure: Failure? = null,
)
