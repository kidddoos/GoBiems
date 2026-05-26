package com.example.testgobiems

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DriverTripDetailActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driver_trip_detail)

        db = DatabaseHelper(this)

        // BACK BUTTON
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        // TEXTVIEW
        val txtRoute = findViewById<TextView>(R.id.txtDetailRoute)
        val txtDate = findViewById<TextView>(R.id.txtDetailDate)
        val txtPrice = findViewById<TextView>(R.id.txtDetailPrice)
        val txtSeat = findViewById<TextView>(R.id.txtDetailSeat)

        // PASSENGER CARD
        val itemPassenger1 = findViewById<LinearLayout>(R.id.itemPassenger1)
        val itemPassenger2 = findViewById<LinearLayout>(R.id.itemPassenger2)
        val itemPassenger3 = findViewById<LinearLayout>(R.id.itemPassenger3)

        // PASSENGER TEXT
        val txtPassengerName1 = findViewById<TextView>(R.id.txtPassengerName1)
        val txtPassengerMajor1 = findViewById<TextView>(R.id.txtPassengerMajor1)

        val txtPassengerName2 = findViewById<TextView>(R.id.txtPassengerName2)
        val txtPassengerMajor2 = findViewById<TextView>(R.id.txtPassengerMajor2)

        val txtPassengerName3 = findViewById<TextView>(R.id.txtPassengerName3)
        val txtPassengerMajor3 = findViewById<TextView>(R.id.txtPassengerMajor3)

        // BUTTON
        val btnEdit = findViewById<Button>(R.id.btnEditTrip)
        val btnDelete = findViewById<Button>(R.id.btnDeleteTrip)

        // GET DATA
        val tripId = intent.getIntExtra("tripId", -1)

        val asal = intent.getStringExtra("asal") ?: ""
        val tujuan = intent.getStringExtra("tujuan") ?: ""
        val tanggal = intent.getStringExtra("tanggal") ?: ""
        val jam = intent.getStringExtra("jam") ?: ""
        val harga = intent.getStringExtra("harga") ?: ""
        val kursi = intent.getStringExtra("kursi") ?: ""
        val deskripsi = intent.getStringExtra("deskripsi") ?: ""

        // SET TEXT
        txtRoute.text = "$asal  →  $tujuan"
        txtDate.text = "$tanggal - $jam"
        txtPrice.text = "Rp $harga / kursi"

        // BOOKING COUNT
        val booked = db.getBookingCountByTripId(tripId)
        val totalSeat = kursi.toIntOrNull() ?: 0
        val sisaSeat = totalSeat - booked

        txtSeat.text = "$booked / $totalSeat kursi terisi • sisa $sisaSeat"

        // LOAD PASSENGERS
        val cursor = db.getBookingsByTripId(tripId)

        var index = 0

        while (cursor.moveToNext()) {

            val nama = cursor.getString(
                cursor.getColumnIndexOrThrow("nama")
            )

            val jurusan = cursor.getString(
                cursor.getColumnIndexOrThrow("jurusan")
            )

            when (index) {

                0 -> {
                    itemPassenger1.visibility = View.VISIBLE
                    txtPassengerName1.text = nama
                    txtPassengerMajor1.text = jurusan
                }

                1 -> {
                    itemPassenger2.visibility = View.VISIBLE
                    txtPassengerName2.text = nama
                    txtPassengerMajor2.text = jurusan
                }

                2 -> {
                    itemPassenger3.visibility = View.VISIBLE
                    txtPassengerName3.text = nama
                    txtPassengerMajor3.text = jurusan
                }
            }

            index++
        }

        cursor.close()

        // BACK
        btnBack.setOnClickListener {
            finish()
        }

        // EDIT
        btnEdit.setOnClickListener {

            val intent = Intent(this, CreateTripActivity::class.java)

            intent.putExtra("tripId", tripId)
            intent.putExtra("asal", asal)
            intent.putExtra("tujuan", tujuan)
            intent.putExtra("tanggal", tanggal)
            intent.putExtra("jam", jam)
            intent.putExtra("harga", harga)
            intent.putExtra("kursi", kursi)
            intent.putExtra("deskripsi", deskripsi)

            startActivity(intent)
        }

        // DELETE
        btnDelete.setOnClickListener {

            val deleted = db.deleteTrip(tripId)

            if (deleted) {
                Toast.makeText(
                    this,
                    "Jadwal berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {

                Toast.makeText(
                    this,
                    "Gagal menghapus jadwal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}