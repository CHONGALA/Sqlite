package com.example.sqllitedemo

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "users.db"
        private const val DATABASE_VERSION = 2
        private const val TABLE_NAME = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_MESSAGE = "message"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val CREATE_TABLE_QUERY = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT,
                $COLUMN_MESSAGE TEXT
            )
        """.trimIndent()
        db?.execSQL(CREATE_TABLE_QUERY)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < newVersion) {
            db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
            onCreate(db)
        }
    }

    override fun onDowngrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        super.onDowngrade(db, oldVersion, newVersion)
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertUser(name: String, message: String): Boolean {
        val db = this.writableDatabase

        // Check if the message already exists for the given name
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME WHERE $COLUMN_NAME = ? AND $COLUMN_MESSAGE = ?", arrayOf(name, message))
        if (cursor.count > 0) {
            cursor.close()
            return false // Message already exists
        }
        cursor.close()

        val contentValues = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_MESSAGE, message)
        }
        val result = db.insert(TABLE_NAME, null, contentValues)
        return result != -1L
    }

    fun getAllUniqueNames(): List<String> {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT DISTINCT $COLUMN_NAME FROM $TABLE_NAME", null)
        val names = mutableListOf<String>()
        while (cursor.moveToNext()) {
            names.add(cursor.getString(0))
        }
        cursor.close()
        return names
    }

    fun getMessagesForName(name: String): List<String> {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_MESSAGE FROM $TABLE_NAME WHERE $COLUMN_NAME = ?", arrayOf(name))
        val messages = mutableListOf<String>()
        while (cursor.moveToNext()) {
            messages.add(cursor.getString(0))
        }
        cursor.close()
        return messages
    }

    fun deleteMessage(name: String, message: String): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_NAME, "$COLUMN_NAME = ? AND $COLUMN_MESSAGE = ?", arrayOf(name, message))
        return result > 0
    }

    fun deleteAllMessagesForName(name: String): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_NAME, "$COLUMN_NAME = ?", arrayOf(name))
        return result > 0
    }
}