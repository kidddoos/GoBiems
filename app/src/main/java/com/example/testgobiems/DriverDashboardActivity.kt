package com.example.testgobiems

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DriverDashboardActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    private lateinit var txtTripRoute: TextView
    private lateinit var txtTripDate: TextView
    private lateinit var txtTripSeat: TextView

    private var tripId = -1
    private var asal = ""
    private var tujuan = ""
    private var tanggal = ""
    private var jam = ""
    private var harga = ""
    private var kursi = ""
    private var deskripsi = ""
    private var driverNama = ""
    private var driverEmail = ""

    private var currentTab = "aktif"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driver_dashboard)

        db = DatabaseHelper(this)

        val pref = getSharedPreferences("GoBiemsSession", MODE_PRIVATE)
        driverEmail = pref.getString("email", "") ?: ""

        val btnProfile = findViewById<ImageView>(R.id.btnProfile)
        val btnBukaTrip = findViewById<Button>(R.id.btnBukaTrip)
        val cardTripDriver = findViewById<LinearLayout>(R.id.cardTripDriver)

        val btnAktif = findViewById<TextView>(R.id.btnAktif)
        val btnSelesai = findViewById<TextView>(R.id.btnSelesai)

        txtTripRoute = findViewById(R.id.txtTripRoute)
        txtTripDate = findViewById(R.id.txtTripDate)
        txtTripSeat = findViewById(R.id.txtTripSeat)

        btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        btnBukaTrip.setOnClickListener {
            startActivity(Intent(this, CreateTripActivity::class.java))
        }

        cardTripDriver.setOnClickListener {
            if (tripId == -1) return@setOnClickListener

            val intent = Intent(this, DriverTripDetailActivity::class.java)
            intent.putExtra("tripId", tripId)
            intent.putExtra("asal", asal)
            intent.putExtra("tujuan", tujuan)
            intent.putExtra("tanggal", tanggal)
            intent.putExtra("jam", jam)
            intent.putExtra("harga", harga)
            intent.putExtra("kursi", kursi)
            intent.putExtra("deskripsi", deskripsi)
            intent.putExtra("driverNama", driverNama)
            intent.putExtra("driverEmail", driverEmail)
            startActivity(intent)
        }

        btnAktif.setOnClickListener {

            currentTab = "aktif"

            btnAktif.setBackgroundResource(R.drawable.bg_navy_button)
            btnAktif.setTextColor(getColor(R.color.white))

            btnSelesai.setBackgroundResource(android.R.color.transparent)
            btnSelesai.setTextColor(getColor(R.color.gray_text))

            loadTrips()
        }

        btnSelesai.setOnClickListener {

            currentTab = "selesai"

            btnSelesai.setBackgroundResource(R.drawable.bg_navy_button)
            btnSelesai.setTextColor(getColor(R.color.white))

            btnAktif.setBackgroundResource(android.R.color.transparent)
            btnAktif.setTextColor(getColor(R.color.gray_text))

            loadTrips()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTrips()
    }

    private fun loadTrips() {
        val cursor = db.getLatestTripByDriverEmail(driverEmail)

        if (cursor.moveToFirst()) {
            val tempTripId = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val tempKursi = cursor.getString(cursor.getColumnIndexOrThrow("kursi"))

            val booked = db.getBookingCountByTripId(tempTripId)
            val totalKursi = tempKursi.toIntOrNull() ?: 0
            val sisa = totalKursi - booked

            val isAktif = sisa > 0
            val isSelesai = sisa <= 0

            if (currentTab == "aktif" && !isAktif) {
                showEmpty("Belum ada jadwal aktif", "Jadwal penuh masuk ke tab selesai")
                cursor.close()
                return
            }

            if (currentTab == "selesai" && !isSelesai) {
                showEmpty("Belum ada jadwal selesai", "Jadwal selesai muncul kalau kursi sudah penuh")
                cursor.close()
                return
            }

            tripId = tempTripId
            asal = cursor.getString(cursor.getColumnIndexOrThrow("asal"))
            tujuan = cursor.getString(cursor.getColumnIndexOrThrow("tujuan"))
            tanggal = cursor.getString(cursor.getColumnIndexOrThrow("tanggal"))
            jam = cursor.getString(cursor.getColumnIndexOrThrow("jam"))
            harga = cursor.getString(cursor.getColumnIndexOrThrow("harga"))
            kursi = tempKursi
            deskripsi = cursor.getString(cursor.getColumnIndexOrThrow("deskripsi"))
            driverNama = cursor.getString(cursor.getColumnIndexOrThrow("driver_nama"))

            txtTripRoute.text = "$asal  →  $tujuan"
            txtTripDate.text = "$tanggal - $jam"

            txtTripSeat.text = if (currentTab == "aktif") {
                "$sisa kursi tersedia • Rp $harga / kursi"
            } else {
                "Selesai • $booked / $totalKursi kursi terisi"
            }

        } else {
            showEmpty("Belum ada jadwal", "Klik + Buat Jadwal Baru")
        }

        cursor.close()
    }

    private fun showEmpty(title: String, subtitle: String) {
        tripId = -1
        txtTripRoute.text = title
        txtTripDate.text = subtitle
        txtTripSeat.text = "-"
    }
}