package com.example.lab7

import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView

    private lateinit var etRoomNumber: EditText
    private lateinit var etFloor: EditText
    private lateinit var etPrice: EditText
    private lateinit var rgRoomType: RadioGroup
    private lateinit var btnAdd: Button
    private lateinit var tvTransferredData: TextView
    private lateinit var tvPriceLabel: TextView
    private lateinit var gestureDetector: GestureDetector

    private val roomsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val changed = result.data?.getBooleanExtra("extra_rooms_changed", false) ?: false
            if (changed) {
                DatabaseManager.clearAll(this)
                HotelManager.getRooms().forEach { DatabaseManager.addRoom(this, it) }
                refreshFreeRooms()
            }
        }
    }

    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult

            if (data.getBooleanExtra("extra_cleared", false)) {
                updateUiForSettings()
                refreshFreeRooms()
                return@registerForActivityResult
            }

            val hotelName = data.getStringExtra("extra_hotel_name")
            val maxFloor = data.getIntExtra("extra_max_floor", -1)
            val currency = data.getStringExtra("extra_currency")

            if (hotelName != null && maxFloor > 0 && currency != null) {
                updateUiForSettings()
                refreshFreeRooms()
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        DatabaseManager.init(this)
        DatabaseManager.loadAllRooms(this)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        etRoomNumber = findViewById(R.id.etRoomNumber)
        etFloor = findViewById(R.id.etFloor)
        etPrice = findViewById(R.id.etPrice)
        rgRoomType = findViewById(R.id.rgRoomType)
        btnAdd = findViewById(R.id.btnAdd)
        tvTransferredData = findViewById(R.id.tvTransferredData)
        tvPriceLabel = findViewById(R.id.tvPriceLabel)

        updateUiForSettings()
        refreshFreeRooms()

        btnAdd.setOnClickListener { addRoom() }

        findViewById<Button>(R.id.btnExport).setOnClickListener {
            StorageManager.exportToDocuments(this)
        }

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.open_drawer, R.string.close_drawer
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { }
                R.id.nav_rooms -> {
                    roomsLauncher.launch(Intent(this, RoomListActivity::class.java))
                }
                R.id.nav_settings -> {
                    settingsLauncher.launch(Intent(this, HotelSettingsActivity::class.java))
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            false
        }

        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 != null && e2.y - e1.y > 150 && abs(e2.y - e1.y) > abs(e2.x - e1.x)) {
                    addRoom()
                    return true
                }
                return false
            }
        })

        findViewById<View>(R.id.gridLayout).setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    private fun updateUiForSettings() {
        supportActionBar?.title = HotelManager.hotelName
        etFloor.hint = "Например, 3 (до ${HotelManager.maxFloor})"
        tvPriceLabel.text = "Цена за сутки (${HotelManager.currency}):"
    }

    private fun refreshFreeRooms() {
        val free = HotelManager.getFreeRooms()
        if (free.isEmpty()) {
            tvTransferredData.text = "Свободных номеров нет."
            return
        }
        val sb = StringBuilder("Свободные номера (${free.size}):\n\n")
        for (r in free) {
            sb.append("№ ${r.number} · этаж ${r.floor} · ${r.type} · ${r.price} ${HotelManager.currency}\n")
        }
        tvTransferredData.text = sb.toString().trimEnd()
    }

    override fun onSupportNavigateUp(): Boolean {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            drawerLayout.openDrawer(GravityCompat.START)
        }
        return true
    }

    private fun addRoom() {
        val roomNumber = etRoomNumber.text.toString()
        val floor = etFloor.text.toString()
        val price = etPrice.text.toString()

        val roomType = when (rgRoomType.checkedRadioButtonId) {
            R.id.rbEconomy -> "Эконом"
            R.id.rbStandard -> "Стандарт"
            R.id.rbLux -> "Люкс"
            else -> "Не выбран"
        }

        val errorMsg = HotelManager.addRoom(roomNumber, floor, price, roomType)

        if (errorMsg != null) {
            Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Номер $roomNumber добавлен", Toast.LENGTH_SHORT).show()
            etRoomNumber.text.clear()
            etFloor.text.clear()
            etPrice.text.clear()
            rgRoomType.check(R.id.rbEconomy)
            val lastAddedRoom = HotelManager.getRooms().last()
            DatabaseManager.addRoom(this, lastAddedRoom)
            refreshFreeRooms()
        }
    }
}