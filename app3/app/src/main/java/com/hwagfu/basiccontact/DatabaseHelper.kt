package com.hwagfu.basiccontact

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Creates and opens the ContactDatabase, and carries the CRUD helpers the
 * activities use.
 *
 * Extends [SQLiteOpenHelper]: the constructor tells the superclass the database
 * name and version, [onCreate] runs the CREATE TABLE when the file does not yet
 * exist, and [onUpgrade] rebuilds the table when the version number changes.
 *
 * Version 2 adds the `avatar` column required by CW2.
 */
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_DETAILS (" +
                "$COLUMN_PERSON_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_NAME TEXT, " +
                "$COLUMN_DOB TEXT, " +
                "$COLUMN_EMAIL TEXT, " +
                "$COLUMN_AVATAR TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DETAILS")
        onCreate(db)
    }

    /**
     * Inserts one contact and returns the primary key SQLite generated for it,
     * or -1 if the insert failed.
     */
    fun insertDetails(person: Person): Long {
        val values = ContentValues().apply {
            put(COLUMN_NAME, person.name)
            put(COLUMN_DOB, person.dateOfBirth)
            put(COLUMN_EMAIL, person.email)
            put(COLUMN_AVATAR, person.avatarKey)
        }
        writableDatabase.use { db ->
            return db.insert(TABLE_DETAILS, null, values)
        }
    }

    /**
     * Reads every contact back as [Person] objects, ordered by name as the
     * lecture example does.
     */
    fun getDetails(): List<Person> {
        val people = mutableListOf<Person>()
        readableDatabase.use { db ->
            val cursor = db.query(
                TABLE_DETAILS,
                arrayOf(COLUMN_PERSON_ID, COLUMN_NAME, COLUMN_DOB, COLUMN_EMAIL, COLUMN_AVATAR),
                null,
                null,
                null,
                null,
                // COLLATE NOCASE, because SQLite's default ordering compares character
                // codes, which would put every lower-case name after every upper-case one
                // ("jason" would sort after "Zoe").
                "$COLUMN_NAME COLLATE NOCASE ASC"
            )
            cursor.use {
                val idIndex = it.getColumnIndexOrThrow(COLUMN_PERSON_ID)
                val nameIndex = it.getColumnIndexOrThrow(COLUMN_NAME)
                val dobIndex = it.getColumnIndexOrThrow(COLUMN_DOB)
                val emailIndex = it.getColumnIndexOrThrow(COLUMN_EMAIL)
                val avatarIndex = it.getColumnIndexOrThrow(COLUMN_AVATAR)

                while (it.moveToNext()) {
                    people += Person(
                        id = it.getLong(idIndex),
                        name = it.getString(nameIndex).orEmpty(),
                        dateOfBirth = it.getString(dobIndex).orEmpty(),
                        email = it.getString(emailIndex).orEmpty(),
                        avatarKey = it.getString(avatarIndex) ?: AvatarCatalog.defaultKey
                    )
                }
            }
        }
        return people
    }

    /** Removes one contact, returning true when a row was actually deleted. */
    fun deletePerson(id: Long): Boolean {
        writableDatabase.use { db ->
            return db.delete(TABLE_DETAILS, "$COLUMN_PERSON_ID = ?", arrayOf(id.toString())) > 0
        }
    }

    companion object {
        const val DATABASE_NAME = "ContactDatabase.db"
        const val DATABASE_VERSION = 2

        const val TABLE_DETAILS = "details"
        const val COLUMN_PERSON_ID = "person_id"
        const val COLUMN_NAME = "name"
        const val COLUMN_DOB = "dob"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_AVATAR = "avatar"
    }
}
