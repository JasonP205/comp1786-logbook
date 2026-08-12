package com.hwagfu.basiccontact

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Covers the form rules that stop bad data reaching the database. */
class ContactValidatorTest {

    private val validAvatar = AvatarCatalog.defaultKey

    private fun error(result: ValidationResult) = (result as ValidationResult.Invalid).error
    private fun person(result: ValidationResult) = (result as ValidationResult.Valid).person

    @Test
    fun completeForm_producesAPerson() {
        val result = ContactValidator.validate("Elena Popa", "2004-03-02", "te10@gre.ac.uk", validAvatar)
        val saved = person(result)

        assertEquals("Elena Popa", saved.name)
        assertEquals("2004-03-02", saved.dateOfBirth)
        assertEquals("te10@gre.ac.uk", saved.email)
        assertEquals(validAvatar, saved.avatarKey)
        assertEquals(Person.NO_ID, saved.id)
    }

    @Test
    fun surroundingSpaces_areTrimmed() {
        val saved = person(
            ContactValidator.validate("  Markus Wolf  ", " 2003-02-01 ", " wm50@gre.ac.uk ", validAvatar)
        )
        assertEquals("Markus Wolf", saved.name)
        assertEquals("wm50@gre.ac.uk", saved.email)
    }

    @Test
    fun emptyName_isRejected() {
        assertEquals(
            ContactError.EMPTY_NAME,
            error(ContactValidator.validate("   ", "2004-03-02", "a@b.co", validAvatar))
        )
    }

    @Test
    fun missingDateOfBirth_isRejected() {
        assertEquals(
            ContactError.EMPTY_DOB,
            error(ContactValidator.validate("Elena", "", "a@b.co", validAvatar))
        )
    }

    @Test
    fun emptyEmail_isRejected() {
        assertEquals(
            ContactError.EMPTY_EMAIL,
            error(ContactValidator.validate("Elena", "2004-03-02", "", validAvatar))
        )
    }

    @Test
    fun malformedEmail_isRejected() {
        listOf("not-an-email", "missing@domain", "@gre.ac.uk", "two@@gre.ac.uk", "spa ce@gre.ac.uk")
            .forEach {
                assertEquals(
                    "Expected $it to be rejected",
                    ContactError.INVALID_EMAIL,
                    error(ContactValidator.validate("Elena", "2004-03-02", it, validAvatar))
                )
            }
    }
}

/** Guards the key-to-drawable mapping the avatar feature depends on. */
class AvatarCatalogTest {

    @Test
    fun avatarKeysAreUnique() {
        assertEquals(
            AvatarCatalog.avatars.size,
            AvatarCatalog.avatars.map { it.key }.distinct().size
        )
    }

    @Test
    fun everyKeyResolvesToItsOwnDrawable() {
        AvatarCatalog.avatars.forEach {
            assertEquals(it.drawableRes, AvatarCatalog.drawableFor(it.key))
        }
    }

    @Test
    fun unknownKeyFallsBackInsteadOfFailing() {
        assertEquals(
            AvatarCatalog.avatars.first().drawableRes,
            AvatarCatalog.drawableFor("no_such_avatar")
        )
    }

    @Test
    fun severalAvatarsAreOffered() {
        assertTrue(AvatarCatalog.avatars.size >= 4)
    }
}
