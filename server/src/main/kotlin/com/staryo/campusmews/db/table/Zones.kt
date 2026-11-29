package com.staryo.campusmews.db.table

import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.core.Table
import kotlinx.serialization.json.JsonElement
import org.jetbrains.exposed.v1.json.jsonb

object Zones : Table("zones") {
    val id = uuid("id").databaseGenerated()
    val name = text("name")
    val shape = jsonb<JsonElement>("shape", Json)
    val band = integer("band").nullable()
    override val primaryKey = PrimaryKey(id)
}
