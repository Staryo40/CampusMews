package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.config.AuthConfig
import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.enums.DetectionIdentityState.MATCHED
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.common.rule.TestImages
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.storage.LocalImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccountProfileTest {
    private val google = FakeIdentityVerifier()
    private val photo = TestImages.jpeg(TestImages.redTopLeftQuadrant())
    private lateinit var images: FakeImageStore
    private lateinit var database: Database
    private lateinit var rows: TestRows
    private lateinit var service: AccountService
    private lateinit var staryo: Player

    @BeforeTest
    fun setUp() {
        val tokens = TokenService(AuthConfig(jwtSecret = "test-secret", googleClientIds = emptyList(), mockAuth = false))
        images = FakeImageStore()
        database = TestDatabase.fresh()
        rows = TestRows(database)
        service =
            AccountService(
                database,
                AccountRepository(),
                tokens,
                images,
                LocalImageUrls("http://test"),
                CaptureRepository(),
                CleanupService(CaptureRepository(), CatRepository()),
            )
        staryo = signUp("account-1", "Staryo")
    }

    @Test
    fun renameCanChangeOnlyTheCase() {
        assertEquals("STARYO", service.rename(staryo.id, "STARYO").username)
    }

    @Test
    fun renameRejectsAnotherPlayersName() {
        signUp("account-2", "Randy")

        val error = assertFailsWith<AccountRejected> { service.rename(staryo.id, "randy") }

        assertEquals(ErrorCode.USERNAME_TAKEN, error.code)
    }

    @Test
    fun setAvatarStoresAJpegAndReturnsItsUrl() {
        val player = service.setAvatar(staryo.id, photo)
        val key = images.saved.keys.single()

        assertTrue(key.startsWith("avatars/${staryo.id}/"))
        assertEquals("http://test/images/$key", player.avatarUrl)
    }

    @Test
    fun setAvatarShrinksLargePhotosTo512() {
        val large = TestImages.jpeg(TestImages.image(1600, 1200) { _, _ -> TestImages.BLUE })

        service.setAvatar(staryo.id, large)
        val stored = ImageIO.read(ByteArrayInputStream(images.saved.values.single()))

        assertEquals(512, stored.width)
        assertEquals(384, stored.height)
    }

    @Test
    fun replacingTheAvatarDeletesTheOldFile() {
        service.setAvatar(staryo.id, photo)
        val oldKey = images.saved.keys.single()
        service.setAvatar(staryo.id, photo)

        assertEquals(listOf(oldKey), images.deleted)
        assertEquals(1, images.saved.size)
    }

    @Test
    fun clearAvatarDeletesTheFile() {
        service.setAvatar(staryo.id, photo)
        val player = service.clearAvatar(staryo.id)

        assertNull(player.avatarUrl)
        assertTrue(images.saved.isEmpty())
    }

    @Test
    fun deleteAccountAnonymisesAndRemovesTheAvatar() {
        service.setAvatar(staryo.id, photo)
        service.deleteAccount(staryo.id)

        assertNull(service.me(staryo.id))
        assertTrue(images.saved.isEmpty())
    }

    @Test
    fun deleteAccountKeepsPhotosByDefault() {
        val photoId = rows.capture(staryo.id, "a.jpg")
        rows.detect(photoId, rows.profile(), MATCHED, revealed = true)
        service.deleteAccount(staryo.id)

        assertEquals(listOf(photoId), transaction(database) { CaptureRepository().captureIdsOf(staryo.id) })
    }

    @Test
    fun deleteAccountWithPhotosDeletesThemAndCatsLeftWithout() {
        val cat = rows.profile()
        val photoId = rows.capture(staryo.id, "a.jpg")
        rows.detect(photoId, cat, MATCHED, revealed = true)
        service.deleteAccount(staryo.id, withPhotos = true)

        assertTrue(transaction(database) { CaptureRepository().captureIdsOf(staryo.id) }.isEmpty())
        assertNull(transaction(database) { CatRepository().profile(cat) })
        assertTrue("a.jpg" in images.deleted)
    }

    @Test
    fun deletedNameCanBeTakenAgain() {
        service.deleteAccount(staryo.id)

        assertEquals("Staryo", signUp("account-2", "Staryo").username)
    }

    @Test
    fun deletedPlayerIsRefused() {
        service.deleteAccount(staryo.id)

        val error = assertFailsWith<AccountRejected> { service.rename(staryo.id, "Back Again") }

        assertEquals(ErrorCode.NOT_SIGNED_IN, error.code)
    }

    private fun signUp(
        credential: String,
        username: String,
    ): Player {
        val needsUsername = assertIs<SignInResult.NeedsUsername>(service.signIn(google, credential))

        return service.completeSignup(needsUsername.signupToken, username).me.player
    }
}
