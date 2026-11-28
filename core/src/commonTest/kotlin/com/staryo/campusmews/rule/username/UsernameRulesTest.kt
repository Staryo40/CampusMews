package com.staryo.campusmews.rule.username

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UsernameRulesTest {
    @Test
    fun spacesAreTrimmedAndCollapsed() {
        assertEquals("Siti Fan", normalizeUsername("  Siti    Fan "))
    }

    @Test
    fun lettersDigitsUnderscoresAndSingleSpacesAreAllowed() {
        assertNull(usernameFormatProblemOf("siti_fan 2"))
        assertNull(usernameFormatProblemOf("Siti Fan"))
    }

    @Test
    fun tooShortAndTooLongAreRejected() {
        assertEquals(UsernameFormatProblem.TOO_SHORT, usernameFormatProblemOf("ab"))
        assertEquals(UsernameFormatProblem.TOO_SHORT, usernameFormatProblemOf("   ab   "))
        assertEquals(UsernameFormatProblem.TOO_LONG, usernameFormatProblemOf("a".repeat(21)))
    }

    @Test
    fun otherCharactersAreRejected() {
        assertEquals(UsernameFormatProblem.INVALID_CHARACTER, usernameFormatProblemOf("siti!"))
        assertEquals(UsernameFormatProblem.INVALID_CHARACTER, usernameFormatProblemOf("siti.fan"))
        assertEquals(UsernameFormatProblem.INVALID_CHARACTER, usernameFormatProblemOf("gâry"))
    }

    @Test
    fun keyIgnoresCaseAndExtraSpaces() {
        assertEquals(usernameKey("Siti Fan"), usernameKey("  siti   FAN "))
    }
}
