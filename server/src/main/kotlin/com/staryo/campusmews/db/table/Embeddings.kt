package com.staryo.campusmews.db.table

import org.jetbrains.exposed.v1.core.Table

object Embeddings : Table("embeddings") {
    val detectionId = uuid("detection_id").references(Detections.id)
    val embeddingVersion = text("embedding_version")
    val vector = vector("vector", null)
    override val primaryKey = PrimaryKey(detectionId, embeddingVersion)
}
