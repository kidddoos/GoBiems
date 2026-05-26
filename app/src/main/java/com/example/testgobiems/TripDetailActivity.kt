package com.example.testgobiems

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class TripDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trip_detail)

        val db = DatabaseHelper(this)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnPesan = findViewById<Button>(R.id.btnPesan)

        val txtRoute = findViewById<TextView>(R.id.txtDetailRoute)
        val txtDate = findViewById<TextView>(R.id.txtTanggalRealTime)
        val txtPrice = findViewById<TextView>(R.id.txtDetailPrice)
        val txtSeat = findViewById<TextView>(R.id.txtDetailSeat)
        val txtDriverName = findViewById<TextView>(R.id.txtDriverName)

        val tripId = intent.getIntExtra("tripId", -1)
        val asal = intent.getStringExtra("asal") ?: "-"
        val tujuan = intent.getStringExtra("tujuan") ?: "-"
        val tanggal = intent.getStringExtra("tanggal") ?: "-"
        val jam = intent.getStringExtra("jam") ?: "-"
        val harga = intent.getStringExtra("harga") ?: "0"
        val kursi = intent.getStringExtra("kursi") ?: "0"
        val driverNama = intent.getStringExtra("driverNama") ?: "Driver"
        val driverPhone = intent.getStringExtra("driverPhone") ?: ""

        val totalSeat = kursi.toIntOrNull() ?: 0
        val bookedSeat = db.getBookingCountByTripId(tripId)
        val sisaSeat = totalSeat - bookedSeat

        txtRoute.text = "$asal  →\n$tujuan"
        txtDate.text = "$tanggal - $jam"
        txtPrice.text = "Rp $harga / kursi"
        txtSeat.text = "Sisa $sisaSeat kursi"
        txtDriverName.text = driverNama

        if (sisaSeat <= 0) {
            btnPesan.text = "Kursi Penuh"
            btnPesan.isEnabled = false
            btnPesan.alpha = 0.5f
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnPesan.setOnClickListener {
            if (sisaSeat <= 0) {
                Toast.makeText(this, "Maaf, kursi sudah penuh", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val paymentIntent = Intent(this, PaymentActivity::class.java)
            paymentIntent.putExtra("tripId", tripId)
            paymentIntent.putExtra("asal", asal)
            paymentIntent.putExtra("tujuan", tujuan)
            paymentIntent.putExtra("tanggal", tanggal)
            paymentIntent.putExtra("jam", jam)
            paymentIntent.putExtra("harga", harga)
            paymentIntent.putExtra("kursi", kursi)
            paymentIntent.putExtra("driverNama", driverNama)
            paymentIntent.putExtra("driverPhone", driverPhone)

            startActivity(paymentIntent)
        }
    }
}