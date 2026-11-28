package com.staryo.campusmews.common.network

import io.ktor.client.engine.HttpClientEngine

expect fun httpEngine(): HttpClientEngine
