package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.protocol.request.CredentialKind

// ID tokens "account-…" and codes "code-…" (for account "account-…") check out
internal class FakeIdentityVerifier(
    override val provider: String = "google",
) : IdentityVerifier {
    override fun accountIdOf(
        credential: String,
        kind: CredentialKind,
        loopback: Loopback?,
    ): String? =
        when (kind) {
            CredentialKind.ID_TOKEN -> credential.takeIf { it.startsWith("account-") }
            CredentialKind.CODE -> credential.takeIf { it.startsWith("code-") }?.replaceFirst("code-", "account-")
        }
}
