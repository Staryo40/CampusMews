package com.staryo.campusmews.protocol

import kotlinx.serialization.json.Json

val ApiJson =
    Json {
        ignoreUnknownKeys = true
    }
