package com.staryo.campusmews.feature.account.data

import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.model.player.PlayerStats
import com.staryo.campusmews.protocol.error.ErrorCode

class AccountRepository(
    private val accountApi: AccountApi,
    private val collectionApi: CollectionApi,
    private val session: Session,
) {
    suspend fun rename(username: String): Player = accountApi.rename(username).also(session::updatePlayer)

    suspend fun setAvatar(photo: ByteArray): Player = accountApi.setAvatar(photo).also(session::updatePlayer)

    suspend fun clearAvatar(): Player = accountApi.clearAvatar().also(session::updatePlayer)

    suspend fun stats(): PlayerStats = collectionApi.stats()

    suspend fun history(): List<CaptureHistoryEntry> = collectionApi.history()

    suspend fun collection(): List<CatSummary> = collectionApi.personalCollection()

    suspend fun deleteAccount(withPhotos: Boolean = false) {
        try {
            accountApi.deleteAccount(withPhotos)
        } catch (e: ApiException) {
            // already gone: an earlier try worked and only its reply was lost
            if (e.code != ErrorCode.NOT_FOUND) throw e
        }
        session.signOut()
    }
}
