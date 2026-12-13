package com.example.lab7

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import java.io.*

object StorageManager {

    private const val PREFS_NAME = "HotelPrefs"
    private const val KEY_HOTEL_NAME = "hotel_name"
    private const val KEY_MAX_FLOOR = "max_floor"
    private const val KEY_CURRENCY = "currency"
    private const val BINARY_FILE_NAME = "rooms_data.bin"

    // SharedPreferences
    fun saveSettings(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_HOTEL_NAME, HotelManager.hotelName)
            putInt(KEY_MAX_FLOOR, HotelManager.maxFloor)
            putString(KEY_CURRENCY, HotelManager.currency)
            apply()
        }
    }

    fun loadSettings(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val name = prefs.getString(KEY_HOTEL_NAME, "Мой отель") ?: "Мой отель"
        val floor = prefs.getInt(KEY_MAX_FLOOR, 20)
        val curr = prefs.getString(KEY_CURRENCY, "руб.") ?: "руб."
        HotelManager.applySettings(name, floor, curr)
    }

    // Бинарный файл в App-specific storage
    fun saveRooms(context: Context) {
        try {
            val file = File(context.filesDir, BINARY_FILE_NAME)
            ObjectOutputStream(FileOutputStream(file)).use { oos ->
                oos.writeObject(ArrayList(HotelManager.getRooms()))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadRooms(context: Context) {
        try {
            val file = File(context.filesDir, BINARY_FILE_NAME)
            if (!file.exists()) return

            ObjectInputStream(FileInputStream(file)).use { ois ->
                val loadedRooms = ois.readObject() as? ArrayList<HotelManager.Room> ?: return
                HotelManager.clearAll()
                loadedRooms.forEach { room ->
                    HotelManager.addRoom(room.number, room.floor, room.price, room.type)
                    if (room.isBooked) {
                        HotelManager.updateRoom(
                            room.number, room.number, room.floor, room.price, room.type, true, room.guestName
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // MediaStore (экспорт в Documents)
    fun exportToDocuments(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(context, "Экспорт доступен на Android 10+", Toast.LENGTH_SHORT).show()
            return
        }

        val fileName = "HotelRooms_${System.currentTimeMillis()}.txt"
        val content = "Список номеров отеля \"${HotelManager.hotelName}\":\n\n" +
                HotelManager.getRooms().joinToString("\n") {
                    "Номер ${it.number} | Этаж ${it.floor} | ${it.type} | ${it.price} ${HotelManager.currency} | ${if (it.isBooked) "Забронирован" else "Свободен"}"
                }

        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS)
        }

        val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
        uri?.let {
            resolver.openOutputStream(it)?.use { outputStream ->
                outputStream.write(content.toByteArray())
            }
            Toast.makeText(context, "Сохранено в Documents: $fileName", Toast.LENGTH_LONG).show()
        }
    }
}