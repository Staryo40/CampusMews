package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.account.repository.UserRow
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.feature.common.rule.image.fitWithin
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.rule.username.normalizeUsername
import com.staryo.campusmews.rule.username.usernameFormatProblemOf
import com.staryo.campusmews.rule.username.usernameKey
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.ImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

private const val MOCK_REVIEWER_NAME = "Reviewer"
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
    fun signIn(verifier: IdentityVerifier, credential: String): SignInResult = transaction(database) {
        val accountId = verifier.accountIdOf(credential) ?: throw AccountRejected(ErrorCode.NOT_SIGNED_IN)
        val linked = accountRepository.userByOauth(verifier.provider, accountId)
        
        when {
            linked != null -> signedIn(linked)
            verifier is MockIdentityVerifier -> signedIn(createAccount(verifier.provider, accountId, MOCK_REVIEWER_NAME))
            else -> SignInResult.NeedsUsername(tokenService.issueSignupToken(SignupIdentity(verifier.provider, accountId)))
        }
    }

    fun completeSignup(signupToken: String, username: String): SignInResult.SignedIn = transaction(database) {
        val identity = tokenService.readSignupToken(signupToken) ?: throw AccountRejected(ErrorCode.NOT_SIGNED_IN)
        val linked = accountRepository.userByOauth(identity.provider, identity.providerAccountId)
        
        signedIn(linked ?: createAccount(identity.provider, identity.providerAccountId, checkedUsername(username, null)))
    }

    fun me(userId: Uuid): Player? = transaction(database) {
        accountRepository.user(userId)?.let { playerOf(it) }
    }

    fun rename(userId: Uuid, username: String): Player = transaction(database) {
        activeUser(userId)
        accountRepository.rename(userId, checkedUsername(username, userId))
        playerOf(accountRepository.user(userId)!!)!!
    }

    fun setAvatar(userId: Uuid, imageBytes: ByteArray): Player {
        transaction(database) { activeUser(userId) }
        val newKey = "avatars/$userId/${Uuid.random()}.jpg"
        imageStore.save(newKey, encodeJpeg(fitWithin(loadUprightImage(imageBytes), AVATAR_MAX_SIDE)))
        
        val oldKey = try {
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
        
        return me(userId)!!
    }

    fun clearAvatar(userId: Uuid): Player {
        val oldKey = transaction(database) {
            val user = activeUser(userId)
            accountRepository.setAvatar(userId, null)
            user.avatarKey
        }
        oldKey?.let { imageStore.delete(it) }
        
        return me(userId)!!
    }

    fun deleteAccount(userId: Uuid, withPhotos: Boolean = false) {
        val imageKeys = transaction(database) {
            val user = activeUser(userId)
            val photoKeys = if (withPhotos) captureRepository.captureIdsOf(userId).mapNotNull { cleanupService.deleteCapture(it) } else emptyList()
            accountRepository.anonymise(userId)
            photoKeys + listOfNotNull(user.avatarKey)
        }
        imageKeys.forEach { imageStore.delete(it) }
    }

    private fun activeUser(userId: Uuid): UserRow {
        val user = accountRepository.user(userId)
        if (user?.username == null) throw AccountRejected(ErrorCode.NOT_SIGNED_IN)
        
        return user
    }

    private fun checkedUsername(input: String, exceptUserId: Uuid?): String {
        if (usernameFormatProblemOf(input) != null) throw AccountRejected(ErrorCode.USERNAME_INVALID)
        if (accountRepository.usernameKeyTaken(usernameKey(input), exceptUserId)) throw AccountRejected(ErrorCode.USERNAME_TAKEN)
        
        return normalizeUsername(input)
    }

    private fun createAccount(provider: String, accountId: String, username: String): UserRow {
        val userId = accountRepository.createUser(username)
        accountRepository.linkOauth(userId, provider, accountId)
        
        return accountRepository.user(userId)!!
    }

    private fun signedIn(user: UserRow): SignInResult.SignedIn {
        val player = playerOf(user) ?: throw AccountRejected(ErrorCode.NOT_SIGNED_IN)
        
        return SignInResult.SignedIn(tokenService.issueAccessToken(user.id), player)
    }

    private fun playerOf(user: UserRow): Player? {
        val username = user.username ?: return null
        
        return Player(user.id, username, user.avatarKey?.let { imageUrls.urlFor(it) })
    }
}
