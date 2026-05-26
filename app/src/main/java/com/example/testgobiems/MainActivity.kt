package com.example.testgobiems

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pref = getSharedPreferences(
            "GoBiemsSession",
            MODE_PRIVATE
        )

        val isLogin = pref.getBoolean("isLogin", false)
        val role = pref.getString("role", "")

        // AUTO LOGIN
        if (isLogin) {

            if (role == "driver") {

                startActivity(
                    Intent(this, DriverDashboardActivity::class.java)
                )

            } else {

                startActivity(
                    Intent(this, PassengerDashboardActivity::class.java)
                )
            }

            finish()
            return
        }

        setContentView(R.layout.activity_main)

        val btnDriver = findViewById<Button>(R.id.btnDriver)
        val btnPenumpang = findViewById<Button>(R.id.btnPenumpang)

        val txtRegister = findViewById<TextView>(R.id.txtRegister)

        // LOGIN DRIVER
        btnDriver.setOnClickListener {

            val intent = Intent(
                this,
                LoginActivity::class.java
            )

            intent.putExtra("role", "driver")

            startActivity(intent)
        }

        // LOGIN CUSTOMER
        btnPenumpang.setOnClickListener {

            val intent = Intent(
                this,
                LoginActivity::class.java
            )

            intent.putExtra("role", "customer")

            startActivity(intent)
        }

        // REGISTER
        txtRegister.setOnClickListener {

            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }
    }
}