package com.staryo.campusmews.common.network

class BrowserConnectivity : Connectivity {
    override fun isOnline(): Boolean = navigatorOnLine()
}

private fun navigatorOnLine(): Boolean = js("navigator.onLine")
