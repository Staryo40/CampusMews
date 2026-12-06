package com.staryo.campusmews.feature.account.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.protocol.request.CredentialKind

@Composable
actual fun rememberProviderLauncher(): ProviderLauncher {
    val context = LocalContext.current

    return remember(context) { AndroidProviderLauncher(context) }
}

// Google through the system's account sheet; GitHub in a Custom Tab that comes back by campusmews://auth/github
private class AndroidProviderLauncher(
    private val context: Context,
) : ProviderLauncher {
    override val target: String = "android"

    override suspend fun begin(request: ProviderRequest): ProviderResult =
        when (request.provider) {
            SignInProvider.Google -> google(request.clientId)
            SignInProvider.GitHub -> browser(authorizeUrl(request))
        }

    private suspend fun google(clientId: String): ProviderResult =
        try {
            val option = GetSignInWithGoogleOption.Builder(clientId).build()
            val response =
                CredentialManager
                    .create(
                        context,
                    ).getCredential(context, GetCredentialRequest.Builder().addCredentialOption(option).build())
            val credential = response.credential

            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                ProviderResult.Credential(GoogleIdTokenCredential.createFrom(credential.data).idToken, CredentialKind.ID_TOKEN)
            } else {
                ProviderResult.Failed
            }
        } catch (_: GetCredentialCancellationException) {
            ProviderResult.Cancelled
        } catch (_: GetCredentialException) {
            ProviderResult.Failed
        } catch (_: GoogleIdTokenParsingException) {
            ProviderResult.Failed
        }

    private fun browser(url: String): ProviderResult =
        try {
            CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(url))
            ProviderResult.Redirecting
        } catch (_: ActivityNotFoundException) {
            ProviderResult.Failed
        }
}
