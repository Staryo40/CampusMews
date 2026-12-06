package com.staryo.campusmews.storage

import com.staryo.campusmews.config.R2Config
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.net.URI

class R2Connection(
    config: R2Config,
) {
    private val credentials = StaticCredentialsProvider.create(AwsBasicCredentials.create(config.accessKeyId, config.secretAccessKey))
    private val pathStyle = S3Configuration.builder().pathStyleAccessEnabled(true).build()

    val client: S3Client =
        S3Client
            .builder()
            .endpointOverride(URI.create(config.endpoint))
            .region(Region.of("auto"))
            .credentialsProvider(credentials)
            .serviceConfiguration(pathStyle)
            .httpClient(UrlConnectionHttpClient.create())
            // R2 rejects the SDK's default extra checksums
            .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
            .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
            .build()

    val presigner: S3Presigner =
        S3Presigner
            .builder()
            .endpointOverride(URI.create(config.endpoint))
            .region(Region.of("auto"))
            .credentialsProvider(credentials)
            .serviceConfiguration(pathStyle)
            .build()
}
