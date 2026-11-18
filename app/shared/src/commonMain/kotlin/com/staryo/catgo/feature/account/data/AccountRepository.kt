package com.staryo.catgo.feature.account.data

import com.staryo.catgo.common.session.Session
import com.staryo.catgo.feature.account.api.AccountApi
import com.staryo.catgo.feature.collection.api.CollectionApi
import com.staryo.catgo.model.player.Player
import com.staryo.catgo.model.player.PlayerStats

class AccountRepository(
    private val accountApi: AccountApi,
    private val collectionApi: CollectionApi,
    private val session: Session,
) {
    suspend fun rename(username: String): Player = accountApi.rename(username).also(session::updatePlayer)

    suspend fun setAvatar(photo: ByteArray): Player = accountApi.setAvatar(photo).also(session::updatePlayer)

    suspend fun clearAvatar(): Player = accountApi.clearAvatar().also(session::updatePlayer)

    suspend fun stats(): PlayerStats = collectionApi.stats()

    suspend fun deleteAccount() {
        accountApi.deleteAccount()
        session.signOut()
    }
}
