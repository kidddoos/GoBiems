package com.example.testgobiems

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class CreateTripActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var tripId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_trip)

        db = DatabaseHelper(this)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnSimpan = findViewById<Button>(R.id.btnSimpanTrip)

        val edtAsal = findViewById<EditText>(R.id.edtAsal)
        val edtTujuan = findViewById<EditText>(R.id.edtTujuan)
        val edtTanggal = findViewById<EditText>(R.id.edtTanggal)
        val edtJam = findViewById<EditText>(R.id.edtJam)
        val edtHarga = findViewById<EditText>(R.id.edtHarga)
        val edtKursi = findViewById<EditText>(R.id.edtKursi)
        val edtCatatan = findViewById<EditText>(R.id.edtCatatan)

        edtTanggal.isFocusable = false
        edtTanggal.isClickable = true

        edtTanggal.setOnClickListener {
            val calendar = Calendar.getInstance()

            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val bulan = arrayOf(
                        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
                    )

                    edtTanggal.setText("$dayOfMonth ${bulan[month]} $year")
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            datePicker.show()
        }

        tripId = intent.getIntExtra("tripId", -1)

        if (tripId != -1) {
            edtAsal.setText(intent.getStringExtra("asal"))
            edtTujuan.setText(intent.getStringExtra("tujuan"))
            edtTanggal.setText(intent.getStringExtra("tanggal"))
            edtJam.setText(intent.getStringExtra("jam"))
            edtHarga.setText(intent.getStringExtra("harga"))
            edtKursi.setText(intent.getStringExtra("kursi"))
            edtCatatan.setText(intent.getStringExtra("deskripsi"))
            btnSimpan.text = "Simpan Perubahan"
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {
            val asal = edtAsal.text.toString()
            val tujuan = edtTujuan.text.toString()
            val tanggal = edtTanggal.text.toString()
            val jam = edtJam.text.toString()
            val harga = edtHarga.text.toString()
            val kursi = edtKursi.text.toString()
            val catatan = edtCatatan.text.toString()

            if (asal.isEmpty() || tujuan.isEmpty() || tanggal.isEmpty() || jam.isEmpty() || harga.isEmpty() || kursi.isEmpty()) {
                Toast.makeText(this, "Data jadwal wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val pref = getSharedPreferences("GoBiemsSession", MODE_PRIVATE)
            val driverEmail = pref.getString("email", "") ?: ""
            val driverNama = db.getDriverNameByEmail(driverEmail)
            val driverPhone = db.getDriverPhoneByEmail(driverEmail)

            if (tripId == -1) {
                db.insertTrip(
                    asal,
                    tujuan,
                    tanggal,
                    jam,
                    harga,
                    kursi,
                    catatan,
                    driverNama,
                    driverEmail,
                    driverPhone
                )

                Toast.makeText(this, "Jadwal berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                db.updateTrip(
                    tripId,
                    asal,
                    tujuan,
                    tanggal,
                    jam,
                    harga,
                    kursi,
                    catatan,
                    driverNama,
                    driverEmail,
                    driverPhone
                )

                Toast.makeText(this, "Jadwal berhasil diubah", Toast.LENGTH_SHORT).show()
            }

            finish()
        }
    }
}