package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.config.AuthConfig
import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.storage.LocalImageUrls
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class AccountSignInTest {
    private val google = FakeIdentityVerifier()
    private lateinit var tokens: TokenService
    private lateinit var service: AccountService

    @BeforeTest
    fun setUp() {
        tokens = TokenService(AuthConfig(jwtSecret = "test-secret", googleClientIds = emptyList(), mockAuth = false))
        service =
            AccountService(
                TestDatabase.fresh(),
                AccountRepository(),
                tokens,
                FakeImageStore(),
                LocalImageUrls("http://test"),
                CaptureRepository(),
                CleanupService(CaptureRepository(), CatRepository()),
            )
    }

    @Test
    fun unverifiedCredentialIsRejected() {
        val error = assertFailsWith<AccountRejected> { service.signIn(google, "forged") }

        assertEquals(ErrorCode.NOT_SIGNED_IN, error.code)
    }

    @Test
    fun newPlayerNeedsUsername() {
        assertIs<SignInResult.NeedsUsername>(service.signIn(google, "account-1"))
    }

    @Test
    fun signupCreatesAccountAndLaterSignInFindsIt() {
        val signedUp = service.completeSignup(signupTokenFor("account-1"), "Staryo")
        val signedIn = assertIs<SignInResult.SignedIn>(service.signIn(google, "account-1"))

        assertEquals("Staryo", signedUp.me.player.username)
        assertEquals(signedUp.me.player.id, signedIn.me.player.id)
        assertEquals(signedUp.me.player.id, tokens.readAccessToken(signedIn.accessToken))
    }

    @Test
    fun sameAccountIdOnAnotherProviderIsANewPlayer() {
        service.completeSignup(signupTokenFor("account-1"), "Staryo")

        assertIs<SignInResult.NeedsUsername>(service.signIn(FakeIdentityVerifier("github"), "account-1"))
    }

    @Test
    fun signupNormalisesSpaces() {
        assertEquals(
            "Mr Cat",
            service
                .completeSignup(signupTokenFor("account-1"), "  Mr   Cat ")
                .me.player.username,
        )
    }

    @Test
    fun signupRejectsTakenUsernameIgnoringCase() {
        service.completeSignup(signupTokenFor("account-1"), "Staryo")

        val error = assertFailsWith<AccountRejected> { service.completeSignup(signupTokenFor("account-2"), "sTARYO") }

        assertEquals(ErrorCode.USERNAME_TAKEN, error.code)
    }

    @Test
    fun signupRejectsInvalidUsername() {
        val error = assertFailsWith<AccountRejected> { service.completeSignup(signupTokenFor("account-1"), "no!") }

        assertEquals(ErrorCode.USERNAME_INVALID, error.code)
    }

    @Test
    fun signupWithBadTokenIsRejected() {
        val error = assertFailsWith<AccountRejected> { service.completeSignup("not-a-token", "Staryo") }

        assertEquals(ErrorCode.NOT_SIGNED_IN, error.code)
    }

    @Test
    fun repeatedSignupSignsIntoTheExistingAccount() {
        val token = signupTokenFor("account-1")
        val first = service.completeSignup(token, "Staryo")
        val second = service.completeSignup(token, "Someone Else")

        assertEquals(first.me.player, second.me.player)
    }

    @Test
    fun mockSignInWithANewCredentialGoesThroughSetup() {
        val mock = MockIdentityVerifier()
        val needsName = assertIs<SignInResult.NeedsUsername>(service.signIn(mock, "new-player-1"))
        val player = service.completeSignup(needsName.signupToken, "Gajah Mada").me.player
        val again = assertIs<SignInResult.SignedIn>(service.signIn(mock, "new-player-1"))

        assertEquals(player, again.me.player)
        assertIs<SignInResult.NeedsUsername>(service.signIn(mock, "new-player-2"))
    }

    @Test
    fun theNewPlayerKeepsTheIdItWasPromised() {
        val needsName = assertIs<SignInResult.NeedsUsername>(service.signIn(google, "account-1"))

        assertEquals(
            needsName.playerId,
            service
                .completeSignup(needsName.signupToken, "Staryo")
                .me.player.id,
        )
    }

    @Test
    fun aDeletedAccountsSignupCannotBeReplayed() {
        val token = signupTokenFor("account-1")
        service.deleteAccount(
            service
                .completeSignup(token, "Staryo")
                .me.player.id,
        )

        val error = assertFailsWith<AccountRejected> { service.completeSignup(token, "Staryo") }

        assertEquals(ErrorCode.NOT_SIGNED_IN, error.code)
    }

    @Test
    fun theSamplePlayerIsTheMockAccountCalledSample() {
        assertNull(service.samplePlayer())
        val needsName = assertIs<SignInResult.NeedsUsername>(service.signIn(MockIdentityVerifier(), SAMPLE_ACCOUNT))
        val sample = service.completeSignup(needsName.signupToken, "Raden Wijaya").me.player

        assertEquals(sample, service.samplePlayer())
    }

    @Test
    fun blankMockCredentialIsRefused() {
        val error = assertFailsWith<AccountRejected> { service.signIn(MockIdentityVerifier(), "  ") }

        assertEquals(ErrorCode.NOT_SIGNED_IN, error.code)
    }

    @Test
    fun deletedPlayerSignsInAsNew() {
        val player = service.completeSignup(signupTokenFor("account-1"), "Staryo").me.player
        service.deleteAccount(player.id)

        assertIs<SignInResult.NeedsUsername>(service.signIn(google, "account-1"))
    }

    private fun signupTokenFor(credential: String): String =
        assertIs<SignInResult.NeedsUsername>(service.signIn(google, credential)).signupToken
}
