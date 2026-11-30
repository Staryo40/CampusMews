package com.staryo.campusmews.protocol.response

import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class SignInResponseTest {
    private val me = Me(Player(Uuid.random(), "Staryo", null), listOf("google"))

    @Test
    fun signedInCarriesItsType() {
        assertEquals("signedIn", typeOf(SignInResponse.SignedIn("access", me)))
    }

    @Test
    fun needsUsernameCarriesItsType() {
        assertEquals("needsUsername", typeOf(SignInResponse.NeedsUsername("signup")))
    }

    @Test
    fun signedInRoundTrips() {
        val response: SignInResponse = SignInResponse.SignedIn("access", me)
        
        assertEquals(response, ApiJson.decodeFromString<SignInResponse>(ApiJson.encodeToString(response)))
    }

    @Test
    fun needsUsernameRoundTrips() {
        val response: SignInResponse = SignInResponse.NeedsUsername("signup")
        
        assertEquals(response, ApiJson.decodeFromString<SignInResponse>(ApiJson.encodeToString(response)))
    }

    @Test
    fun unknownFieldIsIgnored() {
        val json = """{"type": "needsUsername", "signupToken": "signup", "addedLater": true}"""
        
        assertEquals(SignInResponse.NeedsUsername("signup"), ApiJson.decodeFromString<SignInResponse>(json))
    }

    private fun typeOf(response: SignInResponse): String =
        ApiJson.parseToJsonElement(ApiJson.encodeToString(response)).jsonObject.getValue("type").jsonPrimitive.content
}
