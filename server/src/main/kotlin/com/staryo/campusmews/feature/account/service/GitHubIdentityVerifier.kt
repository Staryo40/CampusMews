package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.config.OAuthClient
import com.staryo.campusmews.protocol.request.CredentialKind
import kotlinx.serialization.json.JsonPrimitive

// a code from GitHub's redirect: exchanged for a token, used once to read the account's id
class GitHubIdentityVerifier(
    private val client: OAuthClient,
    private val redirectUri: String,
    private val http: OAuthHttp = OAuthHttp(),
    private val tokenUrl: String = "https://github.com/login/oauth/access_token",
    private val userUrl: String = "https://api.github.com/user",
) : IdentityVerifier {
    override val provider: String = "github"

    override fun accountIdOf(credential: String, kind: CredentialKind): String? {
        if (kind != CredentialKind.CODE) return null
        val answer = http.postForm(
            tokenUrl,
            mapOf("client_id" to client.id, "client_secret" to client.secret, "code" to credential, "redirect_uri" to redirectUri),
        )
        val token = (answer?.get("access_token") as? JsonPrimitive)?.content ?: return null

        return (http.getJson(userUrl, token)?.get("id") as? JsonPrimitive)?.content
    }
}
