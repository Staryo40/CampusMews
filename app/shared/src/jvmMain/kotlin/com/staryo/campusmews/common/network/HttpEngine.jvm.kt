package com.staryo.campusmews.common.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.java.Java

actual fun httpEngine(): HttpClientEngine = Java.create()
