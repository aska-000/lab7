package com.example.lab7

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class HotelSettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hotel_settings)

        val etHotelName = findViewById<EditText>(R.id.etHotelName)
        val etMaxFloor = findViewById<EditText>(R.id.etMaxFloor)
        val rgCurrency = findViewById<RadioGroup>(R.id.rgCurrency)
        val btnApply = findViewById<Button>(R.id.btnApplySettings)
        val btnClear = findViewById<Button>(R.id.btnClearRooms)
        val btnBack = findViewById<Button>(R.id.btnBackSettings)

        etHotelName.setText(HotelManager.hotelName)
        etMaxFloor.setText(HotelManager.maxFloor.toString())
        when (HotelManager.currency) {
            "$" -> rgCurrency.check(R.id.rbUsd)
            "€" -> rgCurrency.check(R.id.rbEur)
            else -> rgCurrency.check(R.id.rbRub)
        }

        btnApply.setOnClickListener {
            val name = etHotelName.text.toString().trim()
            val floorStr = etMaxFloor.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(this, "Введите название отеля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val maxFloor = floorStr.toIntOrNull()
            if (maxFloor == null || maxFloor !in 1..30) {
                Toast.makeText(this, "Максимальный этаж: от 1 до 30", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currency = when (rgCurrency.checkedRadioButtonId) {
                R.id.rbUsd -> "$"
                R.id.rbEur -> "€"
                else -> "руб."
            }

            HotelManager.applySettings(name, maxFloor, currency)
            StorageManager.saveSettings(this)

            val resultIntent = Intent().apply {
                putExtra("extra_hotel_name", HotelManager.hotelName)
                putExtra("extra_max_floor", HotelManager.maxFloor)
                putExtra("extra_currency", HotelManager.currency)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        btnClear.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Сброс номеров")
                .setMessage("Удалить все добавленные номера? Действие необратимо.")
                .setPositiveButton("Да, удалить") { _, _ ->
                    HotelManager.clearAll()
                    DatabaseManager.clearAll(this)
                    val resultIntent = Intent().apply {
                        putExtra("extra_cleared", true)
                    }
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }

        btnBack.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}