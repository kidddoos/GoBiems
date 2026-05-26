package com.example.testgobiems

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PaymentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnConfirm = findViewById<Button>(R.id.btnConfirm)

        val txtPaymentRoute = findViewById<TextView>(R.id.txtPaymentRoute)
        val txtPaymentDate = findViewById<TextView>(R.id.txtPaymentDate)
        val txtPaymentDriver = findViewById<TextView>(R.id.txtPaymentDriver)
        val txtPaymentTotal = findViewById<TextView>(R.id.txtPaymentTotal)

        val tripId = intent.getIntExtra("tripId", -1)
        val asal = intent.getStringExtra("asal") ?: "-"
        val tujuan = intent.getStringExtra("tujuan") ?: "-"
        val tanggal = intent.getStringExtra("tanggal") ?: "-"
        val jam = intent.getStringExtra("jam") ?: "-"
        val harga = intent.getStringExtra("harga") ?: "0"
        val driverNama = intent.getStringExtra("driverNama") ?: "Driver"
        val driverPhone = intent.getStringExtra("driverPhone") ?: ""

        txtPaymentRoute.text = "$asal → $tujuan"
        txtPaymentDate.text = "$tanggal - $jam"
        txtPaymentDriver.text = "Driver: $driverNama"
        txtPaymentTotal.text = "Total   Rp $harga"

        btnBack.setOnClickListener {
            finish()
        }

        btnConfirm.setOnClickListener {
            val pref = getSharedPreferences("GoBiemsSession", MODE_PRIVATE)

            val nama = pref.getString("nama", "-") ?: "-"
            val nim = pref.getString("nim", "-") ?: "-"
            val jurusan = pref.getString("jurusan", "-") ?: "-"
            val email = pref.getString("email", "-") ?: "-"

            val db = DatabaseHelper(this)

            db.insertBooking(
                tripId,
                nama,
                nim,
                jurusan,
                email
            )

            val bookingIntent = Intent(this, BookingDetailActivity::class.java)
            bookingIntent.putExtra("asal", asal)
            bookingIntent.putExtra("tujuan", tujuan)
            bookingIntent.putExtra("tanggal", tanggal)
            bookingIntent.putExtra("jam", jam)
            bookingIntent.putExtra("harga", harga)
            bookingIntent.putExtra("driverNama", driverNama)
            bookingIntent.putExtra("driverPhone", driverPhone)

            startActivity(bookingIntent)
            finish()
        }
    }
}