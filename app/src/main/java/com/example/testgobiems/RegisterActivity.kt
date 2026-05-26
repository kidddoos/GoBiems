package com.example.testgobiems

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var selectedRole = "customer"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        db = DatabaseHelper(this)

        val btnBack = findViewById<ImageView>(R.id.btnBack)

        val rbDriver = findViewById<RadioButton>(R.id.rbDriver)
        val rbCustomer = findViewById<RadioButton>(R.id.rbCustomer)

        val layoutPhone = findViewById<LinearLayout>(R.id.layoutPhone)

        val edtNama = findViewById<EditText>(R.id.edtNama)
        val edtNim = findViewById<EditText>(R.id.edtNim)
        val edtJurusan = findViewById<EditText>(R.id.edtJurusan)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPhone = findViewById<EditText>(R.id.edtPhone)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)

        val btnDaftar = findViewById<Button>(R.id.btnDaftar)

        rbDriver.setOnClickListener {
            selectedRole = "driver"
            layoutPhone.visibility = View.VISIBLE
        }

        rbCustomer.setOnClickListener {
            selectedRole = "customer"
            layoutPhone.visibility = View.GONE
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnDaftar.setOnClickListener {

            val nama = edtNama.text.toString()
            val nim = edtNim.text.toString()
            val jurusan = edtJurusan.text.toString()
            val email = edtEmail.text.toString()
            val phone = edtPhone.text.toString()
            val password = edtPassword.text.toString()

            if (nama.isEmpty() ||
                nim.isEmpty() ||
                jurusan.isEmpty() ||
                email.isEmpty() ||
                password.isEmpty()
            ) {

                Toast.makeText(
                    this,
                    "Semua data wajib diisi",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (!email.endsWith("@student.ubm.ac.id")) {

                Toast.makeText(
                    this,
                    "Gunakan email student UBM",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (selectedRole == "driver") {

                if (phone.isEmpty()) {

                    Toast.makeText(
                        this,
                        "Nomor WhatsApp driver wajib diisi",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                val success = db.insertDriver(
                    nama,
                    nim,
                    jurusan,
                    email,
                    password,
                    phone
                )

                if (success) {

                    Toast.makeText(
                        this,
                        "Register driver berhasil",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this,
                        "Register driver gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } else {

                val success = db.insertCustomer(
                    nama,
                    nim,
                    jurusan,
                    email,
                    password
                )

                if (success) {

                    Toast.makeText(
                        this,
                        "Register customer berhasil",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this,
                        "Register customer gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}