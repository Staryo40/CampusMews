package com.staryo.campusmews.feature.account.data

import androidx.compose.runtime.Composable
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.protocol.request.CredentialKind
import com.staryo.campusmews.protocol.response.AuthOptions
import io.ktor.http.URLBuilder

// what a provider needs to sign you in; state comes back with a redirect
data class ProviderRequest(
    val provider: SignInProvider,
    val clientId: String,
    val callbackUrl: String,
    val state: String,
)

sealed interface ProviderResult {
    // redirectUri and codeVerifier: a code that came back to the desktop app's own address
    data class Credential(
        val value: String,
        val kind: CredentialKind,
        val redirectUri: String? = null,
        val codeVerifier: String? = null,
    ) : ProviderResult

    // the browser has it; the answer comes back through ProviderRedirects
    data object Redirecting : ProviderResult

    data object Cancelled : ProviderResult

    data object Failed : ProviderResult
}

// asks Google or GitHub on this platform
interface ProviderLauncher {
    // the start of every state this platform makes, so the server knows where to send the code
    val target: String

    fun clientIdOf(
        provider: SignInProvider,
        options: AuthOptions,
    ): String? =
        when (provider) {
            SignInProvider.Google -> options.googleClientId
            SignInProvider.GitHub -> options.githubClientId
        }

    suspend fun begin(request: ProviderRequest): ProviderResult
}

@Composable
expect fun rememberProviderLauncher(): ProviderLauncher

// the provider's sign-in page in a browser, coming back to the callback with a code; codeChallenge: PKCE's, when the app exchanges through a verifier
fun authorizeUrl(
    request: ProviderRequest,
    codeChallenge: String? = null,
): String {
    val base =
        when (request.provider) {
            SignInProvider.Google -> "https://accounts.google.com/o/oauth2/v2/auth"
            SignInProvider.GitHub -> "https://github.com/login/oauth/authorize"
        }

    return URLBuilder(base)
        .apply {
            parameters.append("client_id", request.clientId)
            parameters.append("redirect_uri", request.callbackUrl)
            parameters.append("state", request.state)
            if (request.provider == SignInProvider.Google) {
                parameters.append("response_type", "code")
                parameters.append("scope", "openid")
            }
            codeChallenge?.let {
                parameters.append("code_challenge", it)
                parameters.append("code_challenge_method", "S256")
            }
        }.buildString()
}
