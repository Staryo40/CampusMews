package com.staryo.campusmews.storage

import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.NoSuchKeyException
import software.amazon.awssdk.services.s3.model.PutObjectRequest

class R2ImageStore(
    private val client: S3Client,
    private val bucket: String,
) : ImageStore {
    override fun save(
        imageKey: String,
        bytes: ByteArray,
    ) {
        val request =
            PutObjectRequest
                .builder()
                .bucket(bucket)
                .key(imageKey)
                .contentType("image/jpeg")
                .build()
        client.putObject(request, RequestBody.fromBytes(bytes))
    }

    override fun delete(imageKey: String) {
        client.deleteObject(
            DeleteObjectRequest
                .builder()
                .bucket(bucket)
                .key(imageKey)
                .build(),
        )
    }

    override fun load(imageKey: String): ByteArray? =
        try {
            client
                .getObjectAsBytes(
                    GetObjectRequest
                        .builder()
                        .bucket(bucket)
                        .key(imageKey)
                        .build(),
                ).asByteArray()
        } catch (_: NoSuchKeyException) {
            null
        }
}
