package com.example.cpen321application

import java.util.Locale

// Mirrors backend/src/validation.ts so most mistakes are caught before a request is sent.
internal const val PASSWORD_MIN_LENGTH = 8
internal const val PASSWORD_MAX_LENGTH = 128
internal const val DISPLAY_NAME_MAX_LENGTH = 60

private val USERNAME_PATTERN = Regex("^[a-z0-9][a-z0-9_.-]{2,29}$")
private val EMAIL_PATTERN = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
private val PHONE_PATTERN = Regex("^\\+?[0-9 ()-]+$")

// Each rule pairs a failed check with its message; the first failed rule is reported.
private fun firstError(vararg rules: Pair<Boolean, String>): String? = rules.firstOrNull { it.first }?.second

internal fun normalizeUsername(input: String): String = input.trim().lowercase(Locale.ROOT)

internal fun usernameError(input: String): String? =
    "Use 3-30 letters, numbers, dots, hyphens or underscores for your username."
        .takeUnless { USERNAME_PATTERN.matches(normalizeUsername(input)) }

internal fun normalizeEmail(input: String): String = input.trim().lowercase(Locale.ROOT)

internal fun normalizeDisplayName(input: String): String = input.trim().replace(Regex("\\s+"), " ")

internal fun emailError(input: String): String? {
    val email = normalizeEmail(input)
    return firstError(
        email.isEmpty() to "Enter your email.",
        (email.length > 254 || !EMAIL_PATTERN.matches(email)) to "Enter a valid email address.",
    )
}

internal fun passwordError(input: String): String? = firstError(
    (input.length < PASSWORD_MIN_LENGTH) to tf("Use at least %1\$d characters.", PASSWORD_MIN_LENGTH),
    (input.length > PASSWORD_MAX_LENGTH) to tf("Use at most %1\$d characters.", PASSWORD_MAX_LENGTH),
)

internal fun confirmPasswordError(password: String, confirmation: String): String? =
    "Passwords do not match.".takeUnless { password == confirmation }

internal fun displayNameError(input: String): String? {
    val name = normalizeDisplayName(input)
    return firstError(
        name.isEmpty() to "Enter your name.",
        (name.length > DISPLAY_NAME_MAX_LENGTH) to tf("Use at most %1\$d characters.", DISPLAY_NAME_MAX_LENGTH),
        name.any { it.isISOControl() } to "Remove unsupported characters.",
    )
}

// An empty phone number is allowed; otherwise it needs 7-15 digits including the country code.
internal fun phoneNumberError(input: String): String? {
    val value = input.trim()
    val digits = value.count { it in '0'..'9' }
    val valid = value.isEmpty() || (value.length <= 32 && PHONE_PATTERN.matches(value) && digits in 7..15)
    return "Use 7–15 digits, including the country code.".takeUnless { valid }
}
