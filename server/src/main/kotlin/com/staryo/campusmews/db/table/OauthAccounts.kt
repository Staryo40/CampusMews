package com.staryo.campusmews.db.table

import org.jetbrains.exposed.v1.core.Table

object OauthAccounts : Table("oauth_accounts") {
    val userId = uuid("user_id").references(Users.id)
    val provider = text("provider")
    val providerAccountId = text("provider_account_id")
    override val primaryKey = PrimaryKey(userId, provider)
}
