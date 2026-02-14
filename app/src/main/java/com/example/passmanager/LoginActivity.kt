package com.example.passmanager

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

class LoginActivity : AppCompatActivity() {
    private lateinit var etMasterPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etMasterPassword = findViewById(R.id.etMasterPassword)
        btnLogin = findViewById(R.id.btnLogin)

        sharedPreferences = getSharedPreferences("AppPref", MODE_PRIVATE)

        btnLogin.setOnClickListener {
            val inputPassword = etMasterPassword.text.toString()
            val savedPassword = sharedPreferences.getString("MASTER_PASSWORD", null)

            if (savedPassword == null) {
                sharedPreferences.edit()
                    .putString("MASTER_PASSWORD", inputPassword)
                    .apply()
                Toast.makeText(this, "Master Password berhasil dibuat", Toast.LENGTH_SHORT).show()
                goToMain()
            } else {
                if (inputPassword == savedPassword) {
                    goToMain()
                } else {
                    Snackbar.make(findViewById(android.R.id.content),
                        "Please enter a valid password and try again.",
                        Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun goToMain() {
        val sharedPreferences = getSharedPreferences("AppPref", MODE_PRIVATE)
        sharedPreferences.edit()
            .putBoolean("IS_LOGGED_IN", true)
            .apply()

        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}