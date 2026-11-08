package com.staryo.catgo.feature.capture.service

import com.staryo.catgo.feature.capture.rule.identify.IdentifiedCat
import com.staryo.catgo.feature.capture.rule.identify.Identifier

internal class FakeIdentifier : Identifier {
    override val embeddingVersion: String = "test"
    var cats: List<IdentifiedCat> = emptyList()

    override fun identify(image: ByteArray): List<IdentifiedCat> = cats
}
