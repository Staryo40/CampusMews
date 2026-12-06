package com.staryo.campusmews.db.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

object Users : Table("users") {
    val id = uuid("id").databaseGenerated()
    val username = text("username").nullable()
    val avatarKey = text("avatar_key").nullable()
    val createdAt = timestamp("created_at").databaseGenerated()
    override val primaryKey = PrimaryKey(id)
}
