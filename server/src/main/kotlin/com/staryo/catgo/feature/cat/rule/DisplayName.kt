package com.staryo.catgo.feature.cat.rule

fun displayName(name: String?, placeholderNumber: Int, placeholderZone: String): String =
    name ?: "Cat $placeholderNumber · $placeholderZone"
