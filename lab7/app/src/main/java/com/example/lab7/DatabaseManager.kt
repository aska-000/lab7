package com.example.lab7

import android.content.ContentValues
import android.content.Context

object DatabaseManager {

    private var dbHelper: DatabaseHelper? = null

    fun init(context: Context) {
        if (dbHelper == null) {
            dbHelper = DatabaseHelper(context.applicationContext)
        }
    }

    fun addRoom(context: Context, room: HotelManager.Room) {
        val db = dbHelper?.writableDatabase ?: return
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_NUMBER, room.number)
            put(DatabaseHelper.COLUMN_FLOOR, room.floor)
            put(DatabaseHelper.COLUMN_PRICE, room.price)
            put(DatabaseHelper.COLUMN_TYPE, room.type)
        }
        val roomId = db.insert(DatabaseHelper.TABLE_ROOMS, null, values)

        if (room.isBooked && roomId != -1L) {
            addBooking(db, roomId, room.guestName ?: "Гость")
        }
    }

    fun updateRoom(context: Context, oldNumber: String, room: HotelManager.Room) {
        val db = dbHelper?.writableDatabase ?: return
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_NUMBER, room.number)
            put(DatabaseHelper.COLUMN_FLOOR, room.floor)
            put(DatabaseHelper.COLUMN_PRICE, room.price)
            put(DatabaseHelper.COLUMN_TYPE, room.type)
        }
        db.update(DatabaseHelper.TABLE_ROOMS, values, "${DatabaseHelper.COLUMN_NUMBER} = ?", arrayOf(oldNumber))

        val cursor = db.query(DatabaseHelper.TABLE_ROOMS, arrayOf(DatabaseHelper.COLUMN_ID),
            "${DatabaseHelper.COLUMN_NUMBER} = ?", arrayOf(room.number), null, null, null)

        if (cursor.moveToFirst()) {
            val roomId = cursor.getLong(0)

            if (room.isBooked) {
                db.delete(DatabaseHelper.TABLE_BOOKINGS, "${DatabaseHelper.COLUMN_ROOM_ID} = ?", arrayOf(roomId.toString()))
                addBooking(db, roomId, room.guestName ?: "Гость")
            } else {
                db.delete(DatabaseHelper.TABLE_BOOKINGS, "${DatabaseHelper.COLUMN_ROOM_ID} = ?", arrayOf(roomId.toString()))
            }
        }
        cursor.close()
    }

    fun deleteRoom(context: Context, roomNumber: String) {
        val db = dbHelper?.writableDatabase ?: return
        db.delete(DatabaseHelper.TABLE_ROOMS, "${DatabaseHelper.COLUMN_NUMBER} = ?", arrayOf(roomNumber))
    }

    fun clearAll(context: Context) {
        val db = dbHelper?.writableDatabase ?: return
        db.delete(DatabaseHelper.TABLE_ROOMS, null, null)
    }

    private fun addBooking(db: android.database.sqlite.SQLiteDatabase, roomId: Long, guestName: String) {
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_ROOM_ID, roomId)
            put(DatabaseHelper.COLUMN_GUEST_NAME, guestName)
        }
        db.insert(DatabaseHelper.TABLE_BOOKINGS, null, values)
    }

    fun loadAllRooms(context: Context) {
        init(context)
        val db = dbHelper?.readableDatabase ?: return

        HotelManager.clearAll()

        val cursor = db.query(DatabaseHelper.TABLE_ROOMS, null, null, null, null, null, null)

        if (cursor.moveToFirst()) {
            do {
                val number = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NUMBER))
                val floor = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FLOOR))
                val price = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRICE))
                val type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE))
                val roomId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))

                var guestName: String? = null
                val bookingCursor = db.query(
                    DatabaseHelper.TABLE_BOOKINGS,
                    arrayOf(DatabaseHelper.COLUMN_GUEST_NAME),
                    "${DatabaseHelper.COLUMN_ROOM_ID} = ?",
                    arrayOf(roomId.toString()), null, null, null
                )
                if (bookingCursor.moveToFirst()) {
                    guestName = bookingCursor.getString(0)
                }
                bookingCursor.close()

                HotelManager.addRoom(number, floor, price, type)
                if (guestName != null) {
                    HotelManager.updateRoom(number, number, floor, price, type, true, guestName)
                }

            } while (cursor.moveToNext())
        }
        cursor.close()
    }
}