package com.example.testgobiems

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class VehicleActivity : AppCompatActivity() {

    private lateinit var imgVehicle: ImageView
    private lateinit var txtUploadHint: TextView

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->

            if (uri != null) {

                imgVehicle.setImageURI(uri)

                txtUploadHint.text = "Foto kendaraan berhasil ditambahkan"

                val pref = getSharedPreferences(
                    "GoBiemsSession",
                    MODE_PRIVATE
                )

                pref.edit()
                    .putString("vehicleImageUri", uri.toString())
                    .apply()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vehicle)

        // BACK
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        // SAVE BUTTON
        val btnSave =
            findViewById<Button>(R.id.btnSimpanPerubahan)

        // CARD FOTO
        val cardVehiclePhoto =
            findViewById<LinearLayout>(R.id.cardVehiclePhoto)

        // IMAGE
        imgVehicle =
            findViewById(R.id.imgVehicle)

        // TEXT UPLOAD
        txtUploadHint =
            findViewById(R.id.txtUploadHint)

        // INPUT
        val edtMerk =
            findViewById<EditText>(R.id.edtMerk)

        val edtPlat =
            findViewById<EditText>(R.id.edtPlat)

        val edtWarna =
            findViewById<EditText>(R.id.edtWarna)

        val edtKursi =
            findViewById<EditText>(R.id.edtKursi)

        // SHARED PREF
        val pref = getSharedPreferences(
            "GoBiemsSession",
            MODE_PRIVATE
        )

        // LOAD FOTO
        val savedImage =
            pref.getString("vehicleImageUri", null)

        if (savedImage != null) {

            imgVehicle.setImageURI(
                Uri.parse(savedImage)
            )

            txtUploadHint.text =
                "Foto kendaraan sudah ditambahkan"
        }

        // LOAD DATA
        edtMerk.setText(
            pref.getString("vehicleMerk", "")
        )

        edtPlat.setText(
            pref.getString("vehiclePlat", "")
        )

        edtWarna.setText(
            pref.getString("vehicleWarna", "")
        )

        edtKursi.setText(
            pref.getString("vehicleKursi", "")
        )

        // BACK
        btnBack.setOnClickListener {
            finish()
        }

        // PICK IMAGE
        cardVehiclePhoto.setOnClickListener {

            pickImageLauncher.launch("image/*")
        }

        // SAVE
        btnSave.setOnClickListener {

            val merk = edtMerk.text.toString()
            val plat = edtPlat.text.toString()
            val warna = edtWarna.text.toString()
            val kursi = edtKursi.text.toString()

            pref.edit()
                .putString("vehicleMerk", merk)
                .putString("vehiclePlat", plat)
                .putString("vehicleWarna", warna)
                .putString("vehicleKursi", kursi)
                .apply()

            Toast.makeText(
                this,
                "Data kendaraan berhasil disimpan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}