package com.staryo.campusmews.storage

import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes

class LocalImageStore(
    private val root: Path,
) : ImageStore {
    override fun save(
        imageKey: String,
        bytes: ByteArray,
    ) {
        val file = root.resolve(imageKey)
        file.parent.createDirectories()
        file.writeBytes(bytes)
    }

    override fun delete(imageKey: String) {
        root.resolve(imageKey).deleteIfExists()
    }

    override fun load(imageKey: String): ByteArray? = root.resolve(imageKey).takeIf { it.exists() }?.readBytes()
}
