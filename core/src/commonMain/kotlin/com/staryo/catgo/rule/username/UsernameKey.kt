package com.staryo.catgo.rule.username

fun usernameKey(input: String): String = normalizeUsername(input).lowercase()
