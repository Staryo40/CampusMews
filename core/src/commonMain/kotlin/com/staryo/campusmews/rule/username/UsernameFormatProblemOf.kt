package com.staryo.campusmews.rule.username

const val USERNAME_MIN_LENGTH = 3
const val USERNAME_MAX_LENGTH = 20

private val ALLOWED = Regex("^[A-Za-z0-9_]+( [A-Za-z0-9_]+)*$")

fun usernameFormatProblemOf(input: String): UsernameFormatProblem? {
    val username = normalizeUsername(input)
    
    return when {
        username.length < USERNAME_MIN_LENGTH -> UsernameFormatProblem.TOO_SHORT
        username.length > USERNAME_MAX_LENGTH -> UsernameFormatProblem.TOO_LONG
        !ALLOWED.matches(username) -> UsernameFormatProblem.INVALID_CHARACTER
        else -> null
    }
}
