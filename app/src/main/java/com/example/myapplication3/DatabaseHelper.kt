
package com.example.myapplication3

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "StudentDatabase.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_NAME = "students"

        private const val COL_ID = "id"
        private const val COL_NAME = "full_name"
        private const val COL_REG = "reg_number"
        private const val COL_EMAIL = "email"
        private const val COL_PHONE = "phone"
        private const val COL_GENDER = "gender"
    }

    // Create students table
    override fun onCreate(db: SQLiteDatabase) {

        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_EMAIL TEXT UNIQUE NOT NULL,
                $COL_REG TEXT UNIQUE NOT NULL,
                $COL_PHONE TEXT NOT NULL,
                $COL_GENDER TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    // Upgrade database
    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // Check for duplicate email or registration number
    fun checkDuplicate(regNumber: String, email: String): Boolean {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NAME WHERE $COL_REG = ? OR $COL_EMAIL = ?",
            arrayOf(regNumber, email)
        )

        val exists = cursor.count > 0
        cursor.close()

        return exists
    }

    // Insert student details
    fun insertStudent(
        name: String,
        regNumber: String,
        email: String,
        phone: String,
        gender: String
    ): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_REG, regNumber)
            put(COL_EMAIL, email)
            put(COL_PHONE, phone)
            put(COL_GENDER, gender)
        }

        return db.insert(TABLE_NAME, null, values)
    }

    // Retrieve all students
    fun getAllStudents(): Cursor {

        val db = readableDatabase

        return db.rawQuery(
            "SELECT * FROM $TABLE_NAME",
            null
        )
    }
}