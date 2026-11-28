package com.staryo.campusmews.feature.capture.service

import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.identify.Identifier

internal class FakeIdentifier : Identifier {
    override val embeddingVersion: String = "test"
    var cats: List<IdentifiedCat> = emptyList()

    override fun identify(image: ByteArray): List<IdentifiedCat> = cats
}
