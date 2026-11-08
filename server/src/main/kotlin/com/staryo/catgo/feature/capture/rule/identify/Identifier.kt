package com.staryo.catgo.feature.capture.rule.identify

interface Identifier {
    val embeddingVersion: String

    fun identify(image: ByteArray): List<IdentifiedCat>
}
