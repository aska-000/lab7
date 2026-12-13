package com.example.lab7

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "hotel.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_ROOMS = "rooms"
        const val COLUMN_ID = "_id"
        const val COLUMN_NUMBER = "number"
        const val COLUMN_FLOOR = "floor"
        const val COLUMN_PRICE = "price"
        const val COLUMN_TYPE = "type"

        const val TABLE_BOOKINGS = "bookings"
        const val COLUMN_BOOKING_ID = "_id"
        const val COLUMN_ROOM_ID = "room_id"
        const val COLUMN_GUEST_NAME = "guest_name"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createRoomsTable = """
            CREATE TABLE $TABLE_ROOMS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NUMBER TEXT UNIQUE NOT NULL,
                $COLUMN_FLOOR TEXT NOT NULL,
                $COLUMN_PRICE TEXT NOT NULL,
                $COLUMN_TYPE TEXT NOT NULL
            )
        """.trimIndent()

        val createBookingsTable = """
            CREATE TABLE $TABLE_BOOKINGS (
                $COLUMN_BOOKING_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ROOM_ID INTEGER NOT NULL,
                $COLUMN_GUEST_NAME TEXT NOT NULL,
                FOREIGN KEY ($COLUMN_ROOM_ID) REFERENCES $TABLE_ROOMS($COLUMN_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createRoomsTable)
        db.execSQL(createBookingsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKINGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ROOMS")
        onCreate(db)
    }
}