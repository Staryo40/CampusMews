package com.staryo.campusmews.storage

import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import java.time.Duration

private val URL_VALIDITY: Duration = Duration.ofHours(24)

class R2ImageUrls(
    private val presigner: S3Presigner,
    private val bucket: String,
) : ImageUrls {
    override fun urlFor(imageKey: String): String {
        val request =
            GetObjectPresignRequest
                .builder()
                .signatureDuration(URL_VALIDITY)
                .getObjectRequest(
                    GetObjectRequest
                        .builder()
                        .bucket(bucket)
                        .key(imageKey)
                        .build(),
                ).build()

        return presigner.presignGetObject(request).url().toString()
    }
}
