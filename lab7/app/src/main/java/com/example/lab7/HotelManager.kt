package com.example.lab7

import java.io.Serializable

object HotelManager {

    private val roomsList = StringBuilder()
    private val usedRoomNumbers = mutableSetOf<String>()
    private val rooms = mutableListOf<Room>()

    var hotelName: String = "Мой отель"
        private set
    var maxFloor: Int = 20
        private set
    var currency: String = "руб."
        private set

    data class Room(
        val number: String,
        val floor: String,
        val price: String,
        val type: String,
        var isBooked: Boolean = false,
        var guestName: String? = null
    ) : Serializable

    fun applySettings(newName: String, newMaxFloor: Int, newCurrency: String) {
        hotelName = newName.trim().ifEmpty { "Мой отель" }
        maxFloor = newMaxFloor.coerceIn(1, 30)
        currency = newCurrency
        rebuildRoomsText()
    }

    fun addRoom(roomNumber: String, floor: String, price: String, roomType: String): String? {
        val number = roomNumber.trim()
        val floorStr = floor.trim()
        val priceStr = price.trim()

        if (number.isEmpty() || floorStr.isEmpty() || priceStr.isEmpty()) {
            return "Заполните все поля!"
        }
        if (usedRoomNumbers.contains(number)) {
            return "Номер $number уже существует!"
        }

        val floorInt = floorStr.toIntOrNull()
        if (floorInt == null || floorInt !in 1..maxFloor) {
            return "Этаж должен быть от 1 до $maxFloor!"
        }

        val priceDouble = priceStr.toDoubleOrNull()
        if (priceDouble == null || priceDouble <= 0) {
            return "Цена должна быть положительным числом!"
        }

        usedRoomNumbers.add(number)
        rooms.add(Room(number, floorStr, priceStr, roomType))
        rebuildRoomsText()
        return null
    }

    fun clearAll() {
        rooms.clear()
        usedRoomNumbers.clear()
        rebuildRoomsText()
    }

    fun removeRoom(roomNumber: String): Boolean {
        val removed = rooms.removeAll { it.number == roomNumber }
        if (removed) {
            usedRoomNumbers.remove(roomNumber)
            rebuildRoomsText()
        }
        return removed
    }

    fun updateRoom(
        oldRoomNumber: String,
        newNumber: String,
        newFloor: String,
        newPrice: String,
        newType: String,
        newIsBooked: Boolean,
        newGuestName: String?
    ): String? {
        val room = rooms.find { it.number == oldRoomNumber } ?: return "Номер не найден!"

        if (oldRoomNumber != newNumber && usedRoomNumbers.contains(newNumber)) {
            return "Номер $newNumber уже существует!"
        }

        val floorInt = newFloor.toIntOrNull()
        if (floorInt == null || floorInt !in 1..maxFloor) {
            return "Этаж должен быть от 1 до $maxFloor!"
        }

        val priceDouble = newPrice.toDoubleOrNull()
        if (priceDouble == null || priceDouble <= 0) {
            return "Цена должна быть положительным числом!"
        }

        if (oldRoomNumber != newNumber) {
            usedRoomNumbers.remove(oldRoomNumber)
            usedRoomNumbers.add(newNumber)
        }

        val index = rooms.indexOf(room)
        rooms[index] = Room(newNumber, newFloor, newPrice, newType, newIsBooked, newGuestName)

        rebuildRoomsText()
        return null
    }

    fun getFreeRooms(): List<Room> = rooms.filter { !it.isBooked }

    private fun rebuildRoomsText() {
        roomsList.setLength(0)
        for (r in rooms) {
            val status = if (r.isBooked) "Забронирован" else "Свободен"
            roomsList.append(
                "Номер: ${r.number}  Этаж: ${r.floor}  Тип: ${r.type}  Цена: ${r.price} $currency  ($status)\n"
            )
        }
    }

    fun getRooms(): List<Room> = rooms.toList()
}