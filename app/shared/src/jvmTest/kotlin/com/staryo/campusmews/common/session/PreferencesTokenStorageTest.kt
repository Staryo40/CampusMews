package com.staryo.campusmews.common.session

import java.util.prefs.Preferences
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class PreferencesTokenStorageTest {
    private val node = Preferences.userRoot().node("itbcatproject-test").node(Uuid.random().toString())
    private val storage = PreferencesTokenStorage(node)

    @AfterTest
    fun removeNode() {
        node.removeNode()
    }

    @Test
    fun emptyStorageReadsNull() {
        assertNull(storage.read())
    }

    @Test
    fun writtenTokenReadsBack() {
        storage.write("token-1")

        assertEquals("token-1", storage.read())
    }

    @Test
    fun clearedStorageReadsNull() {
        storage.write("token-1")
        storage.clear()

        assertNull(storage.read())
    }
}
