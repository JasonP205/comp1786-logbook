package com.hwagfu.basiccontact

/**
 * One row of the `details` table.
 *
 * Lab 5 Part 5 asks for a Person class used both when writing to the database
 * and when reading from it, so [DatabaseHelper] takes and returns these rather
 * than loose strings.
 *
 * [avatarKey] is the extension required by CW2: it names one of the avatar
 * drawables held in `res/drawable`. A key is stored instead of an `R.drawable.*`
 * integer because resource ids are regenerated on every build, so a saved id
 * could point at the wrong picture after the app is rebuilt.
 */
data class Person(
    val id: Long = NO_ID,
    val name: String,
    val dateOfBirth: String,
    val email: String,
    val avatarKey: String
) {
    companion object {
        const val NO_ID = -1L
    }
}
