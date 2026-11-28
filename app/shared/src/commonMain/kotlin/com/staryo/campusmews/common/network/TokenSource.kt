package com.staryo.campusmews.common.network

fun interface TokenSource {
    fun current(): String?
}
