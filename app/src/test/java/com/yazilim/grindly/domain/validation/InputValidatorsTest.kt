package com.yazilim.grindly.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorsTest {

    @Test
    fun `validateEmail accepts valid emails and rejects empty or malformed`() {
        assertNull(InputValidators.validateEmail("hero@grindly.app"))
        assertNull(InputValidators.validateEmail("  arden.dev+rpg@example.com  "))
        assertEquals(EmailValidationError.EMPTY, InputValidators.validateEmail("   "))
        assertEquals(EmailValidationError.INVALID_FORMAT, InputValidators.validateEmail("not-an-email"))
        assertEquals(EmailValidationError.INVALID_FORMAT, InputValidators.validateEmail("hero@domain"))
    }

    @Test
    fun `validatePassword enforces non-empty and minimum 6 characters`() {
        assertNull(InputValidators.validatePassword("secret1"))
        assertEquals(PasswordValidationError.EMPTY, InputValidators.validatePassword(""))
        assertEquals(PasswordValidationError.TOO_SHORT, InputValidators.validatePassword("12345"))
    }

    @Test
    fun `validateConfirmPassword checks exact match`() {
        assertTrue(InputValidators.validateConfirmPassword("abc123", "abc123"))
        assertFalse(InputValidators.validateConfirmPassword("abc123", "abc124"))
    }

    @Test
    fun `validateHeroName checks bounds 2 to 24 chars`() {
        assertNull(InputValidators.validateHeroName("Kaan"))
        assertNull(InputValidators.validateHeroName("Arden the Obsidian Knight".take(24)))
        assertEquals(HeroNameValidationError.EMPTY, InputValidators.validateHeroName("   "))
        assertEquals(HeroNameValidationError.TOO_SHORT, InputValidators.validateHeroName("A"))
        assertEquals(
            HeroNameValidationError.TOO_LONG,
            InputValidators.validateHeroName("A".repeat(25))
        )
    }
}
