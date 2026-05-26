package com.example.testgobiems

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class PassengerDashboardActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    private var selectedTripId = -1
    private var selectedAsal = ""
    private var selectedTujuan = ""
    private var selectedTanggal = ""
    private var selectedJam = ""
    private var selectedHarga = ""
    private var selectedKursi = ""
    private var selectedDriverNama = ""
    private var selectedDriverPhone = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_passenger_dashboard)

        db = DatabaseHelper(this)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnProfile = findViewById<ImageView>(R.id.btnProfile)

        val edtAsal = findViewById<EditText>(R.id.edtAsal)
        val edtTujuan = findViewById<EditText>(R.id.edtTujuan)
        val layoutTanggal = findViewById<LinearLayout>(R.id.layoutTanggal)
        val txtTanggalFilter = findViewById<TextView>(R.id.txtTanggalFilter)
        val btnCari = findViewById<Button>(R.id.btnCari)

        val cardTrip1 = findViewById<LinearLayout>(R.id.cardTrip1)
        val txtRoute1 = findViewById<TextView>(R.id.txtRoute1)
        val txtDate1 = findViewById<TextView>(R.id.txtDate1)
        val txtPrice1 = findViewById<TextView>(R.id.txtPrice1)
        val txtSeat1 = findViewById<TextView>(R.id.txtSeat1)

        btnBack.setOnClickListener {
            finish()
        }

        btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        layoutTanggal.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val bulan = arrayOf(
                        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
                    )

                    txtTanggalFilter.text = "$day ${bulan[month]} $year"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnCari.setOnClickListener {
            loadTrips(
                edtAsal,
                edtTujuan,
                txtTanggalFilter,
                txtRoute1,
                txtDate1,
                txtPrice1,
                txtSeat1
            )
        }

        cardTrip1.setOnClickListener {
            if (selectedTripId == -1) {
                Toast.makeText(this, "Belum ada jadwal yang dipilih", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, TripDetailActivity::class.java)

            intent.putExtra("tripId", selectedTripId)
            intent.putExtra("asal", selectedAsal)
            intent.putExtra("tujuan", selectedTujuan)
            intent.putExtra("tanggal", selectedTanggal)
            intent.putExtra("jam", selectedJam)
            intent.putExtra("harga", selectedHarga)
            intent.putExtra("kursi", selectedKursi)
            intent.putExtra("driverNama", selectedDriverNama)
            intent.putExtra("driverPhone", selectedDriverPhone)

            startActivity(intent)
        }

        loadTrips(
            edtAsal,
            edtTujuan,
            txtTanggalFilter,
            txtRoute1,
            txtDate1,
            txtPrice1,
            txtSeat1
        )
    }

    private fun loadTrips(
        edtAsal: EditText,
        edtTujuan: EditText,
        txtTanggalFilter: TextView,
        txtRoute1: TextView,
        txtDate1: TextView,
        txtPrice1: TextView,
        txtSeat1: TextView
    ) {
        val asalFilter = edtAsal.text.toString().trim()
        val tujuanFilter = edtTujuan.text.toString().trim()

        val tanggalFilter = if (txtTanggalFilter.text.toString().trim() == "Tanggal") {
            ""
        } else {
            txtTanggalFilter.text.toString().trim()
        }

        val cursor = db.getTripsByFilter(
            asalFilter,
            tujuanFilter,
            tanggalFilter
        )

        if (cursor.moveToFirst()) {
            selectedTripId = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            selectedAsal = cursor.getString(cursor.getColumnIndexOrThrow("asal"))
            selectedTujuan = cursor.getString(cursor.getColumnIndexOrThrow("tujuan"))
            selectedTanggal = cursor.getString(cursor.getColumnIndexOrThrow("tanggal"))
            selectedJam = cursor.getString(cursor.getColumnIndexOrThrow("jam"))
            selectedHarga = cursor.getString(cursor.getColumnIndexOrThrow("harga"))
            selectedKursi = cursor.getString(cursor.getColumnIndexOrThrow("kursi"))
            selectedDriverNama = cursor.getString(cursor.getColumnIndexOrThrow("driver_nama"))
            selectedDriverPhone = cursor.getString(cursor.getColumnIndexOrThrow("driver_phone"))

            val booked = db.getBookingCountByTripId(selectedTripId)
            val totalKursi = selectedKursi.toIntOrNull() ?: 0
            val sisaKursi = totalKursi - booked

            txtRoute1.text = "$selectedAsal → $selectedTujuan"
            txtDate1.text = "$selectedTanggal - $selectedJam"
            txtPrice1.text = "Rp $selectedHarga"
            txtSeat1.text = "Sisa $sisaKursi kursi"

        } else {
            selectedTripId = -1
            selectedAsal = ""
            selectedTujuan = ""
            selectedTanggal = ""
            selectedJam = ""
            selectedHarga = ""
            selectedKursi = ""
            selectedDriverNama = ""
            selectedDriverPhone = ""

            txtRoute1.text = "Belum ada jadwal"
            txtDate1.text = "Coba ubah pencarian"
            txtPrice1.text = "-"
            txtSeat1.text = "-"
        }

        cursor.close()
    }
}