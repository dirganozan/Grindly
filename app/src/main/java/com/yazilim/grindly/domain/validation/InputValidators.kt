package com.yazilim.grindly.domain.validation

enum class EmailValidationError {
    EMPTY,
    INVALID_FORMAT
}

enum class PasswordValidationError {
    EMPTY,
    TOO_SHORT
}

enum class HeroNameValidationError {
    EMPTY,
    TOO_SHORT,
    TOO_LONG
}

object InputValidators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    const val MIN_PASSWORD_LENGTH = 6
    const val MIN_HERO_NAME_LENGTH = 2
    const val MAX_HERO_NAME_LENGTH = 24

    fun validateEmail(email: String): EmailValidationError? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> EmailValidationError.EMPTY
            !EMAIL_REGEX.matches(trimmed) -> EmailValidationError.INVALID_FORMAT
            else -> null
        }
    }

    fun validatePassword(password: String): PasswordValidationError? {
        return when {
            password.isEmpty() -> PasswordValidationError.EMPTY
            password.length < MIN_PASSWORD_LENGTH -> PasswordValidationError.TOO_SHORT
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): Boolean =
        password == confirmPassword

    fun validateHeroName(heroName: String): HeroNameValidationError? {
        val trimmed = heroName.trim()
        return when {
            trimmed.isEmpty() -> HeroNameValidationError.EMPTY
            trimmed.length < MIN_HERO_NAME_LENGTH -> HeroNameValidationError.TOO_SHORT
            trimmed.length > MAX_HERO_NAME_LENGTH -> HeroNameValidationError.TOO_LONG
            else -> null
        }
    }
}
