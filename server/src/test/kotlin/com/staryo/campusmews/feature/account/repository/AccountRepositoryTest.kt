package com.staryo.campusmews.feature.account.repository

import com.staryo.campusmews.db.TestDatabase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.Test
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccountRepositoryTest {
    private val repository = AccountRepository()

    @Test
    fun databaseRejectsUsernameDifferingOnlyInCase() {
        val database = TestDatabase.fresh()
        transaction(database) { repository.createUser("Staryo") }

        assertFails { transaction(database) { repository.createUser("staryo") } }
    }

    @Test
    fun usernameKeyTakenIgnoresTheGivenUser() {
        val database = TestDatabase.fresh()

        transaction(database) {
            val staryo = repository.createUser("Staryo")

            assertTrue(repository.usernameKeyTaken("staryo"))
            assertFalse(repository.usernameKeyTaken("staryo", exceptUserId = staryo))
        }
    }
}
