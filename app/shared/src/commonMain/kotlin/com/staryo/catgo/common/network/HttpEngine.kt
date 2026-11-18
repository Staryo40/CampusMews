package com.staryo.catgo.common.network

import io.ktor.client.engine.HttpClientEngine

expect fun httpEngine(): HttpClientEngine
