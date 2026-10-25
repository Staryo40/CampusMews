package com.staryo.catgo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform