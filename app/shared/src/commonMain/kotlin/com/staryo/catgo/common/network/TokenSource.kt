package com.staryo.catgo.common.network

fun interface TokenSource {
    fun current(): String?
}
