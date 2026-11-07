package com.staryo.catgo.feature.capture.identify

interface Identifier {
    fun identify(image: ByteArray): List<IdentifiedCat>
}
