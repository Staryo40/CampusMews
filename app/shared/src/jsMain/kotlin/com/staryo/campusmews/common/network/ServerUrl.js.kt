package com.staryo.campusmews.common.network

actual fun defaultServerUrl(): String = pageOrigin()

private fun pageOrigin(): String = js("window.location.origin")
