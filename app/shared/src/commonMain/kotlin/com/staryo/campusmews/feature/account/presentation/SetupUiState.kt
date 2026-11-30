package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.rule.username.UsernameFormatProblem
import kotlin.uuid.Uuid

data class SetupUiState(
    // null when nobody is signing up
    val signupToken: String? = null,
    val playerId: Uuid? = null,
    val username: String = "",
    // the picked picture, sent once the account exists; null keeps the one made for you
    val picture: ByteArray? = null,
    val problem: UsernameFormatProblem? = null,
    val nameTaken: String? = null,
    val checking: Boolean = false,
) {
    val canContinue: Boolean get() = username.isNotBlank() && problem == null && nameTaken == null
}
