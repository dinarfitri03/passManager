package com.example.passmanager

import android.os.Bundle
import android.content.Intent
import android.content.ClipboardManager
import android.content.ClipData
import android.widget.TextView
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar

class DetailActivity : AppCompatActivity() {
    private val editLauncher =
        registerForActivityResult (
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                setResult(RESULT_OK, result.data)
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbarDetail)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val tvName = findViewById<TextView>(R.id.tvName)
        val tvUsername = findViewById<TextView>(R.id.tvUsername)
        val tvPassword = findViewById<TextView>(R.id.tvPassword)
        val btnToggle = findViewById<ImageButton>(R.id.btnToggle)
        val btnEdit = findViewById<Button>(R.id.btnEdit)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnCopy = findViewById<ImageButton>(R.id.btnCopy)

        val name = intent.getStringExtra("NAME")
        val username = intent.getStringExtra("USERNAME")
        val encryptedPassword = intent.getStringExtra("PASSWORD")
        val realPassword = if (encryptedPassword?.startsWith("ENC:") == true) {
            EncryptionHelper.decrypt(encryptedPassword)
        } else {
            encryptedPassword ?: ""
        }
        val position = intent.getIntExtra("POSITION", -1)

        tvName.text = name
        tvUsername.text = username
        tvPassword.text = "******"

        var isVisible = false

        btnToggle.setOnClickListener {
            if (isVisible) {
                tvPassword.text = "******"
                btnToggle.setImageResource(R.drawable.ic_visibility)
                isVisible = false
            } else {
                tvPassword.text = encryptedPassword?.removePrefix("ENC:")
                btnToggle.setImageResource(R.drawable.ic_visibility_off)
                isVisible = true
            }
        }

        btnEdit.setOnClickListener {
            val editIntent = Intent(this, AddActivity::class.java)
            editIntent.putExtra("NAME", name)
            editIntent.putExtra("USERNAME", username)
            editIntent.putExtra("PASSWORD", realPassword)
            editIntent.putExtra("POSITION", position)

            editLauncher.launch(editIntent)
        }

        btnCopy.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("password", realPassword)
            clipboard.setPrimaryClip(clip)

            Snackbar.make(findViewById(android.R.id.content),
                "Password copied to clipboard",
                Snackbar.LENGTH_SHORT).show()
        }

        btnDelete.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Delete Account")
            builder.setMessage("Are you sure you want to delete this account?")

            builder.setPositiveButton("Delete") { _, _ ->
                val resultIntent = Intent()
                resultIntent.putExtra("DELETE_POSITION", position)

                setResult(RESULT_OK, resultIntent)
                finish()
            }
            builder.setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            builder.show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}