package com.staryo.campusmews.common.network

expect fun defaultServerUrl(): String

// an app can point at another server, e.g. a laptop on the same hotspot; without one, the platform default
class ServerAddress(
    val url: String,
)
