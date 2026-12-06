package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals

class BundledDemoPhotosTest {
    private val photos = demoPhotosOf(javaClass.classLoader.getResource("sample/demo.json")!!.readText())
    private val appFolder = File("../app/shared/src/commonMain/composeResources/files/demo")

    private fun appFiles() =
        Json
            .parseToJsonElement(File(appFolder, "demo.json").readText())
            .jsonArray
            .map {
                it.jsonObject
                    .getValue("file")
                    .jsonPrimitive.content
            }

    @Test
    fun everyAppDemoPhotoIsKnownToTheServer() {
        val hashes = appFiles().map { MessageDigest.getInstance("SHA-256").digest(File(appFolder, it).readBytes()).toHexString() }

        assertEquals(hashes, photos.map { it.sha256 })
    }

    @Test
    fun holdsFivePhotosWithOneLookalikeAndOneFamily() {
        assertEquals(5, photos.size)
        assertEquals(1, photos.flatMap { it.cats }.count { it.looksLike != null })
        assertEquals(3, photos.maxOf { it.cats.size })
    }
}
