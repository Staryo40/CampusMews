package com.staryo.campusmews.feature.account.service

import kotlin.uuid.Uuid

data class SignupIdentity(
    val provider: String,
    val providerAccountId: String,
    // chosen before the account exists
    val playerId: Uuid,
)
