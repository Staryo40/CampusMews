package com.staryo.catgo

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return platform.name
    }
}