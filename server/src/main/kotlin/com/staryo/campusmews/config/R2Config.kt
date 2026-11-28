package com.staryo.campusmews.config

data class R2Config(
    val accountId: String,
    val accessKeyId: String,
    val secretAccessKey: String,
    val bucket: String,
) {
    val endpoint: String get() = "https://$accountId.r2.cloudflarestorage.com"
}
