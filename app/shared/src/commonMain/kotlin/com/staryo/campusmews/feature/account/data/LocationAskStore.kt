package com.staryo.campusmews.feature.account.data

import com.staryo.campusmews.common.session.TokenStorage

// whether this device has shown the location page after a sign-up; asked once, whoever signs up next
class LocationAskStore(
    private val storage: TokenStorage,
) {
    fun asked(): Boolean = storage.read() != null

    fun markAsked() {
        storage.write("asked")
    }
}
