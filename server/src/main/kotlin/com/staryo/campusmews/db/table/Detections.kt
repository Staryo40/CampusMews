package com.staryo.campusmews.db.table

import com.staryo.campusmews.enums.DetectionIdentityState
import org.jetbrains.exposed.v1.core.Table
import org.postgresql.util.PGobject

object Detections : Table("detections") {
    val id = uuid("id").databaseGenerated()
    val captureId = uuid("capture_id").references(Captures.id)
    val boxX1 = integer("box_x1")
    val boxY1 = integer("box_y1")
    val boxX2 = integer("box_x2")
    val boxY2 = integer("box_y2")
    val profileId = uuid("profile_id").references(CatProfiles.id)
    val identityState =
        customEnumeration(
            "identity_state",
            "detection_identity_state",
            { value -> DetectionIdentityState.valueOf((value as String).uppercase()) },
            {
                PGobject().apply {
                    type = "detection_identity_state"
                    value = it.name.lowercase()
                }
            },
        )
    val isRevealed = bool("is_revealed")
    val revealedProfileId = uuid("revealed_profile_id").references(CatProfiles.id).nullable()
    val revealedState =
        customEnumeration(
            "revealed_state",
            "detection_identity_state",
            { value -> DetectionIdentityState.valueOf((value as String).uppercase()) },
            {
                PGobject().apply {
                    type = "detection_identity_state"
                    value = it.name.lowercase()
                }
            },
        )
    val revealedName = text("revealed_name").nullable()
    override val primaryKey = PrimaryKey(id)
}
