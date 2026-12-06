package com.staryo.campusmews.feature.account.data

import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.common.session.TokenStorage
import com.staryo.campusmews.protocol.request.CredentialKind
import io.ktor.http.Url
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

// sign-ins that leave the app for a browser; the one waiting is kept, so it survives the app being closed meanwhile
class ProviderRedirects(
    private val pending: TokenStorage,
    private val session: Session,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val _busy = MutableStateFlow<SignInProvider?>(null)

    // signing in with a code that came back
    val busy: StateFlow<SignInProvider?> = _busy.asStateFlow()
    private val _failed = Channel<SignInProvider>(Channel.CONFLATED)
    val failed: Flow<SignInProvider> = _failed.receiveAsFlow()

    // a fresh state for a sign-in about to leave; only its answer is taken
    fun expect(
        provider: SignInProvider,
        target: String,
    ): String {
        val state = "$target.${Uuid.random().toHexString()}"
        pending.write("${provider.id}\n$state")

        return state
    }

    // true when the address was the answer to the waiting sign-in: a code signs in, anything else was a cancel
    fun deliver(address: String): Boolean {
        val query =
            try {
                Url(address).parameters
            } catch (_: IllegalArgumentException) {
                return false
            }
        val (providerId, expected) = pending.read()?.split('\n', limit = 2)?.takeIf { it.size == 2 } ?: return false
        if (query["state"] != expected) return false
        pending.clear()
        val provider = SignInProvider.entries.firstOrNull { it.id == providerId } ?: return false
        val code = query["code"] ?: return true
        _busy.value = provider
        scope.launch {
            try {
                session.signIn(provider.id, code, CredentialKind.CODE)
            } catch (_: ApiException) {
                _failed.trySend(provider)
            } finally {
                _busy.value = null
            }
        }

        return true
    }
}
