package com.staryo.campusmews.rule.username

fun usernameKey(input: String): String = normalizeUsername(input).lowercase()
