package com.staryo.campusmews.feature.account.repository

import com.staryo.campusmews.db.table.OauthAccounts
import com.staryo.campusmews.db.table.Users
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertReturning
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.uuid.Uuid

class AccountRepository {
    fun user(id: Uuid): UserRow? =
        Users
            .selectAll()
            .where { Users.id eq id }
            .singleOrNull()
            ?.let { toUserRow(it) }

    fun userByOauth(
        provider: String,
        providerAccountId: String,
    ): UserRow? =
        Users
            .innerJoin(OauthAccounts)
            .selectAll()
            .where { (OauthAccounts.provider eq provider) and (OauthAccounts.providerAccountId eq providerAccountId) }
            .singleOrNull()
            ?.let { toUserRow(it) }

    fun usernameKeyTaken(
        usernameKey: String,
        exceptUserId: Uuid? = null,
    ): Boolean =
        Users
            .selectAll()
            .where { Users.username.lowerCase() eq usernameKey }
            .any { it[Users.id] != exceptUserId }

    // without an id the database picks one
    fun createUser(
        username: String,
        id: Uuid? = null,
    ): Uuid =
        Users
            .insertReturning(listOf(Users.id)) {
                id?.let { id -> it[Users.id] = id }
                it[Users.username] = username
            }.single()[Users.id]

    fun linkOauth(
        userId: Uuid,
        provider: String,
        providerAccountId: String,
    ) {
        OauthAccounts.insert {
            it[OauthAccounts.userId] = userId
            it[OauthAccounts.provider] = provider
            it[OauthAccounts.providerAccountId] = providerAccountId
        }
    }

    fun providersOf(userId: Uuid): List<String> =
        OauthAccounts
            .selectAll()
            .where { OauthAccounts.userId eq userId }
            .map { it[OauthAccounts.provider] }
            .sorted()

    fun rename(
        userId: Uuid,
        username: String,
    ) {
        Users.update({ Users.id eq userId }) { it[Users.username] = username }
    }

    fun setAvatar(
        userId: Uuid,
        avatarKey: String?,
    ) {
        Users.update({ Users.id eq userId }) { it[Users.avatarKey] = avatarKey }
    }

    fun anonymise(userId: Uuid) {
        Users.update({ Users.id eq userId }) {
            it[username] = null
            it[avatarKey] = null
        }
        OauthAccounts.deleteWhere { OauthAccounts.userId eq userId }
    }

    private fun toUserRow(row: ResultRow) =
        UserRow(
            id = row[Users.id],
            username = row[Users.username],
            avatarKey = row[Users.avatarKey],
            createdAt = row[Users.createdAt],
        )
}
