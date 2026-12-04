package com.staryo.campusmews.feature.account.data

import androidx.compose.runtime.Composable
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.protocol.request.CredentialKind
import io.ktor.http.URLBuilder

// what a provider needs to sign you in; state comes back with a redirect
data class ProviderRequest(val provider: SignInProvider, val clientId: String, val callbackUrl: String, val state: String)

sealed interface ProviderResult {
    data class Credential(val value: String, val kind: CredentialKind) : ProviderResult
    // the browser has it; the answer comes back through ProviderRedirects
    data object Redirecting : ProviderResult
    data object Cancelled : ProviderResult
    data object Failed : ProviderResult
}

// asks Google or GitHub on this platform
interface ProviderLauncher {
    // the start of every state this platform makes, so the server knows where to send the code
    val target: String

    suspend fun begin(request: ProviderRequest): ProviderResult
}

@Composable
expect fun rememberProviderLauncher(): ProviderLauncher

// the provider's sign-in page in a browser, coming back to the server's callback with a code
fun authorizeUrl(request: ProviderRequest): String {
    val base = when (request.provider) {
        SignInProvider.Google -> "https://accounts.google.com/o/oauth2/v2/auth"
        SignInProvider.GitHub -> "https://github.com/login/oauth/authorize"
    }

    return URLBuilder(base).apply {
        parameters.append("client_id", request.clientId)
        parameters.append("redirect_uri", request.callbackUrl)
        parameters.append("state", request.state)
        if (request.provider == SignInProvider.Google) {
            parameters.append("response_type", "code")
            parameters.append("scope", "openid")
        }
    }.buildString()
}
