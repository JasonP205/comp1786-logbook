package com.hwagfu.basiccontact

/** Reasons a contact form cannot be saved. */
enum class ContactError { EMPTY_NAME, EMPTY_DOB, EMPTY_EMAIL, INVALID_EMAIL }

sealed interface ValidationResult {
    data class Valid(val person: Person) : ValidationResult
    data class Invalid(val error: ContactError) : ValidationResult
}

/**
 * Checks the form before anything reaches the database.
 *
 * Kept free of Android types (its own e-mail pattern rather than
 * `android.util.Patterns`) so the rules can be covered by plain JVM unit tests.
 */
object ContactValidator {

    private val EMAIL_PATTERN = Regex("^[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}$")

    fun validate(name: String, dateOfBirth: String, email: String, avatarKey: String): ValidationResult {
        val trimmedName = name.trim()
        val trimmedDob = dateOfBirth.trim()
        val trimmedEmail = email.trim()

        return when {
            trimmedName.isEmpty() -> ValidationResult.Invalid(ContactError.EMPTY_NAME)
            trimmedDob.isEmpty() -> ValidationResult.Invalid(ContactError.EMPTY_DOB)
            trimmedEmail.isEmpty() -> ValidationResult.Invalid(ContactError.EMPTY_EMAIL)
            !EMAIL_PATTERN.matches(trimmedEmail) -> ValidationResult.Invalid(ContactError.INVALID_EMAIL)
            else -> ValidationResult.Valid(
                Person(
                    name = trimmedName,
                    dateOfBirth = trimmedDob,
                    email = trimmedEmail,
                    avatarKey = avatarKey
                )
            )
        }
    }
}
