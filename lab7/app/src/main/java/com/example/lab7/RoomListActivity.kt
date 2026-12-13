package com.example.lab7

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast

class RoomListActivity : AppCompatActivity() {

    private lateinit var rvRooms: RecyclerView
    private lateinit var tvHeader: TextView
    private var roomsChanged = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_list)

        rvRooms = findViewById(R.id.rvRooms)
        tvHeader = findViewById(R.id.tvRoomListHeader)
        val btnBack = findViewById<Button>(R.id.btnBack)

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvRooms.layoutManager = layoutManager

        refreshList()

        btnBack.setOnClickListener { finishWithResult() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finishWithResult()
            }
        })
    }

    private fun refreshList() {
        val rooms = HotelManager.getRooms()
        tvHeader.text = if (rooms.isEmpty()) {
            "Номеров пока нет. Вернитесь и добавьте номера."
        } else {
            "Список номеров (долгое нажатие для меню)"
        }

        val adapter = RoomAdapter(rooms) { room ->
            showContextMenu(room)
        }
        rvRooms.adapter = adapter
    }

    private fun showContextMenu(room: HotelManager.Room) {
        val options = arrayOf("Редактировать", "Удалить")
        AlertDialog.Builder(this)
            .setTitle("Действия с номером ${room.number}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditDialog(room)
                    1 -> confirmDelete(room.number)
                }
            }
            .show()
    }

    private fun showEditDialog(room: HotelManager.Room) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_room, null)

        val etNumber = dialogView.findViewById<EditText>(R.id.etEditRoomNumber)
        val etFloor = dialogView.findViewById<EditText>(R.id.etEditFloor)
        val etPrice = dialogView.findViewById<EditText>(R.id.etEditPrice)
        val rgType = dialogView.findViewById<RadioGroup>(R.id.rgEditRoomType)
        val cbBooked = dialogView.findViewById<CheckBox>(R.id.cbEditBooked)
        val etGuestName = dialogView.findViewById<EditText>(R.id.etEditGuestName)

        etNumber.setText(room.number)
        etFloor.setText(room.floor)
        etPrice.setText(room.price)
        cbBooked.isChecked = room.isBooked
        etGuestName.setText(room.guestName ?: "")

        when (room.type) {
            "Эконом" -> rgType.check(R.id.rbEditEconomy)
            "Стандарт" -> rgType.check(R.id.rbEditStandard)
            "Люкс" -> rgType.check(R.id.rbEditLux)
        }

        AlertDialog.Builder(this)
            .setTitle("Редактирование номера")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val newNumber = etNumber.text.toString().trim()
                val newFloor = etFloor.text.toString().trim()
                val newPrice = etPrice.text.toString().trim()
                val newType = when (rgType.checkedRadioButtonId) {
                    R.id.rbEditEconomy -> "Эконом"
                    R.id.rbEditStandard -> "Стандарт"
                    R.id.rbEditLux -> "Люкс"
                    else -> "Эконом"
                }
                val newBooked = cbBooked.isChecked
                val newGuestName = etGuestName.text.toString().trim().ifEmpty { null }

                val error = HotelManager.updateRoom(
                    room.number, newNumber, newFloor, newPrice, newType, newBooked, newGuestName
                )

                if (error != null) {
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                } else {
                    roomsChanged = true
                    val updatedRoom = HotelManager.getRooms().find { it.number == newNumber }
                    if (updatedRoom != null) {
                        DatabaseManager.updateRoom(this, room.number, HotelManager.getRooms().find { it.number == newNumber }!!)
                    }
                    refreshList()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun confirmDelete(roomNumber: String) {
        AlertDialog.Builder(this)
            .setTitle("Удаление номера")
            .setMessage("Удалить номер $roomNumber? Действие необратимо.")
            .setPositiveButton("Да, удалить") { _, _ ->
                HotelManager.removeRoom(roomNumber)
                roomsChanged = true
                DatabaseManager.deleteRoom(this, roomNumber)
                refreshList()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun finishWithResult() {
        val resultIntent = Intent().apply {
            putExtra("extra_rooms_changed", roomsChanged)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }
}