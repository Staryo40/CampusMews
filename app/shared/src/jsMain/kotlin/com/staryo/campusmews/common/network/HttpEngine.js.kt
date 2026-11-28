package com.staryo.campusmews.common.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js

actual fun httpEngine(): HttpClientEngine = Js.create()
