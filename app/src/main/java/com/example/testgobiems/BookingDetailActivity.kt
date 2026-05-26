package com.example.testgobiems

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity

class BookingDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_detail)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnCallDriver = findViewById<Button>(R.id.btnCallDriver)
        val btnChatDriver = findViewById<Button>(R.id.btnChat)
        val btnBackHome = findViewById<Button>(R.id.btnBackHome)

        val asal = intent.getStringExtra("asal") ?: "-"
        val tujuan = intent.getStringExtra("tujuan") ?: "-"
        val tanggal = intent.getStringExtra("tanggal") ?: "-"
        val jam = intent.getStringExtra("jam") ?: "-"
        val harga = intent.getStringExtra("harga") ?: "0"
        val driverNama = intent.getStringExtra("driverNama") ?: "Driver"
        val driverPhone = intent.getStringExtra("driverPhone") ?: ""

        findViewById<TextView>(R.id.txtKodeBooking).text = "GBM-260526-001"
        findViewById<TextView>(R.id.txtBookingRoute).text = "$asal → $tujuan"
        findViewById<TextView>(R.id.txtBookingDate).text = "$tanggal - $jam"
        findViewById<TextView>(R.id.txtBookingDriver).text = driverNama
        findViewById<TextView>(R.id.txtBookingVehicle).text = "B 1234 UBM · Honda Brio"
        findViewById<TextView>(R.id.txtBookingPrice).text = "Rp $harga"

        btnBack.setOnClickListener {
            finish()
        }

        btnCallDriver.setOnClickListener {
            Toast.makeText(this, "Menghubungi driver...", Toast.LENGTH_SHORT).show()
        }

        btnChatDriver.setOnClickListener {
            if (driverPhone.isEmpty()) {
                Toast.makeText(this, "Nomor WhatsApp driver belum tersedia", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val pesan = "Halo Kak $driverNama, saya sudah booking tebengan GoBiems untuk rute $asal ke $tujuan pada $tanggal jam $jam."

            val url = "https://wa.me/$driverPhone?text=${Uri.encode(pesan)}"

            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(waIntent)
        }

        btnBackHome.setOnClickListener {
            val intent = Intent(this, PassengerDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}