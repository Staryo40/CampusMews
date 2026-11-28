package com.staryo.campusmews.rule.username

private val WHITESPACE_RUN = Regex("\\s+")

fun normalizeUsername(input: String): String = input.trim().replace(WHITESPACE_RUN, " ")
