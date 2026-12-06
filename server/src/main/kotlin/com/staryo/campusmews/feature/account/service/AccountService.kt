package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.account.repository.UserRow
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.feature.common.rule.image.fitWithin
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.request.CredentialKind
import com.staryo.campusmews.rule.username.normalizeUsername
import com.staryo.campusmews.rule.username.usernameFormatProblemOf
import com.staryo.campusmews.rule.username.usernameKey
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.ImageUrls
import com.staryo.campusmews.storage.deletePhoto
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

private const val AVATAR_MAX_SIDE = 512

class AccountService(
    private val database: Database,
    private val accountRepository: AccountRepository,
    private val tokenService: TokenService,
    private val imageStore: ImageStore,
    private val imageUrls: ImageUrls,
    private val captureRepository: CaptureRepository,
    private val cleanupService: CleanupService,
) {
    // the provider is asked before the transaction: a code exchange is a network call
    fun signIn(
        verifier: IdentityVerifier,
        credential: String,
        kind: CredentialKind = CredentialKind.ID_TOKEN,
        loopback: Loopback? = null,
    ): SignInResult {
        val accountId = verifier.accountIdOf(credential, kind, loopback) ?: throw AccountRejected(ErrorCode.NOT_SIGNED_IN)

        return transaction(database) {
            val linked = accountRepository.userByOauth(verifier.provider, accountId)

            when {
                linked != null -> {
                    signedIn(linked)
                }

                else -> {
                    val identity = SignupIdentity(verifier.provider, accountId, Uuid.random())
                    SignInResult.NeedsUsername(tokenService.issueSignupToken(identity), identity.playerId)
                }
            }
        }
    }

    fun completeSignup(
        signupToken: String,
        username: String,
    ): SignInResult.SignedIn =
        transaction(database) {
            val identity = tokenService.readSignupToken(signupToken) ?: throw AccountRejected(ErrorCode.NOT_SIGNED_IN)
            val linked = accountRepository.userByOauth(identity.provider, identity.providerAccountId)

            signedIn(linked ?: createAccount(identity, checkedUsername(username, null)))
        }

    // local mode's seeded player
    fun samplePlayer(): Player? =
        transaction(database) {
            accountRepository.userByOauth(MOCK_PROVIDER, SAMPLE_ACCOUNT)?.let { playerOf(it) }
        }

    fun me(userId: Uuid): Me? =
        transaction(database) {
            accountRepository.user(userId)?.let { user -> playerOf(user)?.let { Me(it, accountRepository.providersOf(user.id)) } }
        }

    fun rename(
        userId: Uuid,
        username: String,
    ): Player =
        transaction(database) {
            activeUser(userId)
            accountRepository.rename(userId, checkedUsername(username, userId))
            playerOf(accountRepository.user(userId)!!)!!
        }

    fun setAvatar(
        userId: Uuid,
        imageBytes: ByteArray,
    ): Player {
        transaction(database) { activeUser(userId) }
        val newKey = "avatars/$userId/${Uuid.random()}.jpg"
        imageStore.save(newKey, encodeJpeg(fitWithin(loadUprightImage(imageBytes), AVATAR_MAX_SIDE)))

        val oldKey =
            try {
                transaction(database) {
                    val oldKey = activeUser(userId).avatarKey
                    accountRepository.setAvatar(userId, newKey)
                    oldKey
                }
            } catch (e: Exception) {
                imageStore.delete(newKey)
                throw e
            }
        oldKey?.let { imageStore.delete(it) }

        return me(userId)!!.player
    }

    fun clearAvatar(userId: Uuid): Player {
        val oldKey =
            transaction(database) {
                val user = activeUser(userId)
                accountRepository.setAvatar(userId, null)
                user.avatarKey
            }
        oldKey?.let { imageStore.delete(it) }

        return me(userId)!!.player
    }

    fun deleteAccount(
        userId: Uuid,
        withPhotos: Boolean = false,
    ) {
        val imageKeys =
            transaction(database) {
                val user = activeUser(userId)
                val photoKeys =
                    if (withPhotos) {
                        captureRepository
                            .captureIdsOf(
                                userId,
                            ).mapNotNull { cleanupService.deleteCapture(it) }
                    } else {
                        emptyList()
                    }
                accountRepository.anonymise(userId)
                photoKeys to user.avatarKey
            }
        for (key in imageKeys.first) {
            imageStore.deletePhoto(key)
        }
        imageKeys.second?.let { imageStore.delete(it) }
    }

    private fun activeUser(userId: Uuid): UserRow {
        val user = accountRepository.user(userId)
        if (user?.username == null) throw AccountRejected(ErrorCode.NOT_SIGNED_IN)

        return user
    }

    private fun checkedUsername(
        input: String,
        exceptUserId: Uuid?,
    ): String {
        if (usernameFormatProblemOf(input) != null) throw AccountRejected(ErrorCode.USERNAME_INVALID)
        if (accountRepository.usernameKeyTaken(usernameKey(input), exceptUserId)) throw AccountRejected(ErrorCode.USERNAME_TAKEN)

        return normalizeUsername(input)
    }

    private fun createAccount(
        identity: SignupIdentity,
        username: String,
    ): UserRow {
        // this sign-up was already used, by an account deleted since
        if (accountRepository.user(identity.playerId) != null) throw AccountRejected(ErrorCode.NOT_SIGNED_IN)
        val userId = accountRepository.createUser(username, identity.playerId)
        accountRepository.linkOauth(userId, identity.provider, identity.providerAccountId)

        return accountRepository.user(userId)!!
    }

    private fun signedIn(user: UserRow): SignInResult.SignedIn {
        val player = playerOf(user) ?: throw AccountRejected(ErrorCode.NOT_SIGNED_IN)

        return SignInResult.SignedIn(tokenService.issueAccessToken(user.id), Me(player, accountRepository.providersOf(user.id)))
    }

    private fun playerOf(user: UserRow): Player? {
        val username = user.username ?: return null

        return Player(user.id, username, user.avatarKey?.let { imageUrls.urlFor(it) })
    }
}
