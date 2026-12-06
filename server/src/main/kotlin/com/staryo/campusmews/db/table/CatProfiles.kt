package com.staryo.campusmews.db.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

object CatProfiles : Table("cat_profiles") {
    val id = uuid("id").databaseGenerated()
    val name = text("name").nullable()
    val coverCaptureId = uuid("cover_capture_id").references(Captures.id).nullable()
    val createdAt = timestamp("created_at").databaseGenerated()
    val number = integer("number").databaseGenerated()
    override val primaryKey = PrimaryKey(id)
}
