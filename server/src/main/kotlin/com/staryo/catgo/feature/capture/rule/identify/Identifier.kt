package com.staryo.catgo.feature.capture.rule.identify

interface Identifier {
    fun identify(image: ByteArray): List<IdentifiedCat>
}
