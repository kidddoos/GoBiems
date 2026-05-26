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

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val pref = getSharedPreferences("GoBiemsSession", MODE_PRIVATE)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val txtNama = findViewById<TextView>(R.id.txtNama)
        val txtNim = findViewById<TextView>(R.id.txtNim)
        val txtJurusan = findViewById<TextView>(R.id.txtJurusan)
        val txtEmail = findViewById<TextView>(R.id.txtEmail)
        val txtPhone = findViewById<TextView>(R.id.txtPhone)
        val txtRole = findViewById<TextView>(R.id.txtRole)

        val menuAccount = findViewById<LinearLayout>(R.id.menuAccount)
        val menuVehicle = findViewById<LinearLayout>(R.id.menuVehicle)
        val menuHistory = findViewById<LinearLayout>(R.id.menuHistory)
        val menuSetting = findViewById<LinearLayout>(R.id.menuSetting)
        val menuHelp = findViewById<LinearLayout>(R.id.menuHelp)
        val menuAbout = findViewById<LinearLayout>(R.id.menuAbout)

        val role = pref.getString("role", "customer") ?: "customer"

        txtNama.text = pref.getString("nama", "Mahasiswa UBM")
        txtNim.text = pref.getString("nim", "-")
        txtJurusan.text = pref.getString("jurusan", "-")
        txtEmail.text = pref.getString("email", "student@student.ubm.ac.id")
        txtRole.text = if (role == "driver") "Driver" else "Customer"

        if (role == "driver") {
            txtPhone.visibility = View.VISIBLE
            txtPhone.text = pref.getString("phone", "-")
            menuVehicle.visibility = View.VISIBLE
        } else {
            txtPhone.visibility = View.GONE
            menuVehicle.visibility = View.GONE
        }

        btnBack.setOnClickListener {
            finish()
        }

        menuAccount.setOnClickListener {
            Toast.makeText(this, "Informasi Akun", Toast.LENGTH_SHORT).show()
        }

        menuVehicle.setOnClickListener {
            startActivity(Intent(this, VehicleActivity::class.java))
        }

        menuHistory.setOnClickListener {
            Toast.makeText(this, "Riwayat Pesanan", Toast.LENGTH_SHORT).show()
        }

        menuSetting.setOnClickListener {
            Toast.makeText(this, "Pengaturan", Toast.LENGTH_SHORT).show()
        }

        menuHelp.setOnClickListener {
            Toast.makeText(this, "Bantuan & FAQ", Toast.LENGTH_SHORT).show()
        }

        menuAbout.setOnClickListener {
            Toast.makeText(this, "Tentang GoBiems", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            pref.edit().clear().apply()

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)

            finishAffinity()
        }
    }
}