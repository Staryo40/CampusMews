package com.staryo.campusmews.feature.cat.repository

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Users
import com.staryo.campusmews.enums.DetectionIdentityState
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertReturning
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CatRepositoryTest {
    private val repository = CatRepository()

    @Test
    fun createdProfileHasNoNameAndNoCover() {
        val database = TestDatabase.fresh()

        transaction(database) {
            val profile = repository.profile(repository.createProfile())!!
            assertNull(profile.name)
            assertNull(profile.coverCaptureId)
        }
    }

    @Test
    fun publicSightingsAreOnlyMatchedAndConfirmed() {
        val database = TestDatabase.fresh()

        transaction(database) {
            val shooter = Users.insertReturning(listOf(Users.id)) { it[username] = "someamusingcat" }.single()[Users.id]
            val capture =
                Captures
                    .insertReturning(listOf(Captures.id)) {
                        it[shooterId] = shooter
                        it[imageKey] = "a.jpg"
                        it[lat] = -6.8915
                        it[lon] = 107.6107
                    }.single()[Captures.id]
            val profile = repository.createProfile()
            for (state in DetectionIdentityState.entries) {
                Detections.insert {
                    it[captureId] = capture
                    it[boxX1] = 0
                    it[boxY1] = 0
                    it[boxX2] = 10
                    it[boxY2] = 10
                    it[profileId] = profile
                    it[identityState] = state
                    it[isRevealed] = false
                    it[revealedProfileId] = profile
                    it[revealedState] = state
                }
            }
            assertEquals(2, repository.publicSightingsOf(profile).size)
            assertEquals(mapOf(capture to 4), repository.detectionCounts(listOf(capture)))
        }
    }
}
