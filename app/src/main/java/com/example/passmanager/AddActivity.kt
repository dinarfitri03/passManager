package com.example.passmanager

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
class AddActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add)

        val etName = findViewById<EditText>(R.id.etName)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnBack = findViewById<Button>(R.id.btnBack)

        val oldName = intent.getStringExtra("NAME")
        val oldUsername = intent.getStringExtra("USERNAME")
        val oldPassword = intent.getStringExtra("PASSWORD")

        if (oldName != null) {
            etName.setText(oldName)
            etUsername.setText(oldUsername)
            etPassword.setText(oldPassword)
        }

        val position = intent.getIntExtra("POSITION", -1)

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val username = etUsername.text.toString()
            val rawPassword = etPassword.text.toString()
            val encryptedPassword = EncryptionHelper.encrypt(rawPassword)

            val resultIntent = Intent()

            if (position != -1) {
                resultIntent.putExtra("EDIT_POSITION", position)
            }

            resultIntent.putExtra("NAME", name)
            resultIntent.putExtra("USERNAME", username)
            resultIntent.putExtra("PASSWORD", encryptedPassword)

            setResult(RESULT_OK, resultIntent)
            finish()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}