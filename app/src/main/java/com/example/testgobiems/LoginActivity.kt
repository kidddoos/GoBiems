package com.example.testgobiems

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var selectedRole = "customer"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        db = DatabaseHelper(this)

        selectedRole = intent.getStringExtra("role") ?: "customer"

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val txtTitle = findViewById<TextView>(R.id.txtTitle)
        val txtSubtitle = findViewById<TextView>(R.id.txtSubtitle)

        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val txtRegister = findViewById<TextView>(R.id.txtRegister)

        if (selectedRole == "driver") {
            txtTitle.text = "Login Driver"
            txtSubtitle.text = "Masuk sebagai driver GoBiems 🚗"
        } else {
            txtTitle.text = "Login Customer"
            txtSubtitle.text = "Masuk untuk mulai nebeng 🚗"
        }

        btnBack.setOnClickListener {
            finish()
        }

        txtRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString()
            val password = edtPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedRole == "driver") {
                loginAsDriver(email, password)
            } else {
                loginAsCustomer(email, password)
            }
        }
    }

    private fun loginAsDriver(email: String, password: String) {
        if (db.loginDriver(email, password)) {
            val cursor = db.getDriverByEmail(email)

            if (cursor.moveToFirst()) {
                val nama = cursor.getString(cursor.getColumnIndexOrThrow("nama"))
                val nim = cursor.getString(cursor.getColumnIndexOrThrow("nim"))
                val jurusan = cursor.getString(cursor.getColumnIndexOrThrow("jurusan"))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("no_hp"))

                val pref = getSharedPreferences("GoBiemsSession", MODE_PRIVATE)

                pref.edit()
                    .putBoolean("isLogin", true)
                    .putString("email", email)
                    .putString("nama", nama)
                    .putString("nim", nim)
                    .putString("jurusan", jurusan)
                    .putString("phone", phone)
                    .putString("role", "driver")
                    .apply()

                Toast.makeText(this, "Login driver berhasil", Toast.LENGTH_SHORT).show()

                cursor.close()

                startActivity(Intent(this, DriverDashboardActivity::class.java))
                finish()
            } else {
                cursor.close()
                Toast.makeText(this, "Data driver tidak ditemukan", Toast.LENGTH_SHORT).show()
            }

        } else {
            Toast.makeText(this, "Email atau password driver salah", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loginAsCustomer(email: String, password: String) {
        if (db.loginCustomer(email, password)) {
            val cursor = db.getCustomerByEmail(email)

            if (cursor.moveToFirst()) {
                val nama = cursor.getString(cursor.getColumnIndexOrThrow("nama"))
                val nim = cursor.getString(cursor.getColumnIndexOrThrow("nim"))
                val jurusan = cursor.getString(cursor.getColumnIndexOrThrow("jurusan"))

                val pref = getSharedPreferences("GoBiemsSession", MODE_PRIVATE)

                pref.edit()
                    .putBoolean("isLogin", true)
                    .putString("email", email)
                    .putString("nama", nama)
                    .putString("nim", nim)
                    .putString("jurusan", jurusan)
                    .putString("phone", "")
                    .putString("role", "customer")
                    .apply()

                Toast.makeText(this, "Login customer berhasil", Toast.LENGTH_SHORT).show()

                cursor.close()

                startActivity(Intent(this, PassengerDashboardActivity::class.java))
                finish()
            } else {
                cursor.close()
                Toast.makeText(this, "Data customer tidak ditemukan", Toast.LENGTH_SHORT).show()
            }

        } else {
            Toast.makeText(this, "Email atau password customer salah", Toast.LENGTH_SHORT).show()
        }
    }
}