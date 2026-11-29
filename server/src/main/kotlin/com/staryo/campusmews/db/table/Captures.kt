package com.staryo.campusmews.db.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

object Captures : Table("captures") {
    val id = uuid("id").databaseGenerated()
    val shooterId = uuid("shooter_id").references(Users.id)
    val imageKey = text("image_key")
    val lon = double("lon")
    val lat = double("lat")
    val takenAt = timestamp("taken_at").databaseGenerated()
    val clientUploadId = uuid("client_upload_id").nullable()
    override val primaryKey = PrimaryKey(id)
}
