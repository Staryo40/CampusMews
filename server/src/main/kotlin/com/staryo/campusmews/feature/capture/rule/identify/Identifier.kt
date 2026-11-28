package com.staryo.campusmews.feature.capture.rule.identify

interface Identifier {
    val embeddingVersion: String

    fun identify(image: ByteArray): List<IdentifiedCat>
}
