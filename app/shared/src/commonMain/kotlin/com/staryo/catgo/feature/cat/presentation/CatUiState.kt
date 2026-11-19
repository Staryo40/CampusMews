package com.staryo.catgo.feature.cat.presentation

import com.staryo.catgo.common.network.Failure
import com.staryo.catgo.model.cat.CatDetail

data class CatUiState(
    val detail: CatDetail? = null,
    val loading: Boolean = false,
    val failure: Failure? = null,
)
