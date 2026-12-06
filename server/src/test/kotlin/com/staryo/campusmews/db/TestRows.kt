package com.staryo.campusmews.db

import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Users
import com.staryo.campusmews.db.table.Zones
import com.staryo.campusmews.enums.DetectionIdentityState
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertReturning
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

internal class TestRows(
    private val database: Database,
) {
    fun user(name: String): Uuid =
        transaction(database) {
            Users.insertReturning(listOf(Users.id)) { it[username] = name }.single()[Users.id]
        }

    fun profile(name: String? = null): Uuid =
        transaction(database) {
            CatProfiles.insertReturning(listOf(CatProfiles.id)) { it[CatProfiles.name] = name }.single()[CatProfiles.id]
        }

    fun capture(
        shooter: Uuid,
        key: String,
    ): Uuid =
        transaction(database) {
            Captures
                .insertReturning(listOf(Captures.id)) {
                    it[shooterId] = shooter
                    it[imageKey] = key
                    it[lat] = -6.8915
                    it[lon] = 107.6107
                }.single()[Captures.id]
        }

    fun zone(name: String): Uuid =
        transaction(database) {
            Zones
                .insertReturning(listOf(Zones.id)) {
                    it[Zones.name] = name
                    it[shape] =
                        Json.parseToJsonElement(
                            """{"type":"Polygon","coordinates":[[[107.6,-6.9],[107.62,-6.9],[107.62,-6.88],[107.6,-6.88],[107.6,-6.9]]]}""",
                        )
                }.single()[Zones.id]
        }

    fun detect(
        capture: Uuid,
        profile: Uuid,
        state: DetectionIdentityState,
        revealed: Boolean,
    ) = transaction(database) {
        Detections.insert {
            it[captureId] = capture
            it[boxX1] = 0
            it[boxY1] = 0
            it[boxX2] = 10
            it[boxY2] = 10
            it[profileId] = profile
            it[identityState] = state
            it[isRevealed] = revealed
            it[revealedProfileId] = profile
            it[revealedState] = state
        }
    }
}
