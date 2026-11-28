package com.staryo.campusmews.feature.cat.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.model.cat.CatDetail

data class CatUiState(
    val detail: CatDetail? = null,
    val loading: Boolean = false,
    val failure: Failure? = null,
)
