package com.staryo.campusmews.common.session

import kotlin.uuid.Uuid

// a sign-up that isn't finished: what was typed so far comes back with it
data class SignupDraft(
    val signupToken: String,
    val playerId: Uuid,
    val username: String = "",
)

// kept as three lines: token, id, name
class SignupStore(
    private val storage: TokenStorage,
) {
    fun read(): SignupDraft? {
        val (token, id, name) = storage.read()?.split('\n', limit = 3)?.takeIf { it.size == 3 } ?: return null

        return Uuid.parseOrNull(id)?.let { SignupDraft(token, it, name) }
    }

    fun save(draft: SignupDraft) {
        storage.write("${draft.signupToken}\n${draft.playerId}\n${draft.username}")
    }

    fun clear() {
        storage.clear()
    }
}
