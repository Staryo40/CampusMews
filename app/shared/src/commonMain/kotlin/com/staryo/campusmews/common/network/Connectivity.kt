package com.staryo.campusmews.common.network

// tells "you're offline" apart from "the server isn't answering" when a call can't connect
fun interface Connectivity {
    fun isOnline(): Boolean
}
