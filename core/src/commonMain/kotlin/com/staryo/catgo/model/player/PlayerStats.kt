package com.staryo.catgo.model.player

import kotlinx.serialization.Serializable

@Serializable
data class PlayerStats(
    val catsCaught: Int, 
    val captures: Int,
)
