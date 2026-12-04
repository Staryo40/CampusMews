package com.staryo.campusmews.feature.account.data

import androidx.compose.runtime.Composable

@Composable
actual fun rememberProviderLauncher(): ProviderLauncher = WebProviderLauncher

// both providers by leaving the page; the answer comes back as the page's address
private object WebProviderLauncher : ProviderLauncher {
    override val target: String = "web"

    override suspend fun begin(request: ProviderRequest): ProviderResult {
        goTo(authorizeUrl(request))

        return ProviderResult.Redirecting
    }
}

// the page opened with a provider's answer: it's taken, and the code leaves the address bar
fun takeProviderAnswer(redirects: ProviderRedirects) {
    val address = currentAddress()
    if ("state=" !in address) return
    redirects.deliver(address)
    dropQuery()
}

private fun goTo(url: String): Unit = js("window.location.assign(url)")

private fun currentAddress(): String = js("window.location.href")

private fun dropQuery(): Unit = js("window.history.replaceState(null, '', window.location.pathname)")
