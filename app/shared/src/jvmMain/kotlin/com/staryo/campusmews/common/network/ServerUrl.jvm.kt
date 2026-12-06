package com.staryo.campusmews.common.network

actual fun defaultServerUrl(): String = System.getProperty("campusmews.serverUrl") ?: "https://campusmews.aryowisanggeni.com"
