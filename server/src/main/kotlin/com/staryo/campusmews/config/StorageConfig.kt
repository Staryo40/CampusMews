package com.staryo.campusmews.config

import java.nio.file.Path

data class StorageConfig(
    val kind: ImageStoreKind,
    val imageDir: Path,
    val r2: R2Config?,
) {
    companion object {
        fun fromEnvironment(): StorageConfig {
            val kind = env("IMAGE_STORE")?.let { ImageStoreKind.valueOf(it.uppercase()) } ?: ImageStoreKind.LOCAL

            return StorageConfig(
                kind = kind,
                imageDir = Path.of(env("IMAGE_DIR") ?: "images"),
                r2 = if (kind == ImageStoreKind.R2) r2FromEnvironment() else null,
            )
        }

        private fun r2FromEnvironment(): R2Config =
            R2Config(
                accountId = required("R2_ACCOUNT_ID"),
                accessKeyId = required("R2_ACCESS_KEY_ID"),
                secretAccessKey = required("R2_SECRET_ACCESS_KEY"),
                bucket = required("R2_BUCKET"),
            )

        private fun required(name: String): String = requireNotNull(env(name)) { "IMAGE_STORE=r2 needs $name" }

        private fun env(name: String): String? = System.getenv(name)?.takeIf { it.isNotBlank() }
    }
}
