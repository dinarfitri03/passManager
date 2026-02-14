package com.example.passmanager

import android.os.Bundle
import android.widget.SearchView
import android.content.Intent
import android.content.Context
import android.view.Menu
import android.view.MenuItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {
    lateinit var rvPassword: RecyclerView
    val accountList = mutableListOf<Account>()
    val fullList = mutableListOf<Account>()
    lateinit var adapter: PasswordAdapter

    private val addLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data

                // DELETE
                val deletePosition = data?.getIntExtra("DELETE_POSITION", -1)
                if (deletePosition != null && deletePosition != -1) {
                    accountList.removeAt(deletePosition)
                    fullList.removeAt(deletePosition)
                    adapter.notifyDataSetChanged()
                    saveData()
                    return@registerForActivityResult
                }

                // EDIT
                val editPosition = data?.getIntExtra("EDIT_POSITION", -1)
                val name = data?.getStringExtra("NAME") ?: ""
                val username = data?.getStringExtra("USERNAME") ?: ""
                val password = data?.getStringExtra("PASSWORD") ?: ""

                if (editPosition != null && editPosition != -1) {
                    accountList[editPosition] = Account(name, username, password)
                    fullList[editPosition] = Account(name, username, password)
                    adapter.notifyDataSetChanged()
                    saveData()
                    return@registerForActivityResult
                }

                // ADD
                if (name.isNotEmpty()) {
                    val newAccount = Account(name, username, password)
                    accountList.add(newAccount)
                    fullList.add(newAccount)
                    adapter.notifyDataSetChanged()
                    saveData()
                }
            }
        }

    private fun saveData() {
        val sharedPreferences = getSharedPreferences("PASS_PREF", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        val gson = Gson()
        val json = gson.toJson(accountList)

        editor.putString("ACCOUNT_LIST", json)
        editor.apply()
    }

    private fun loadData() {
        val sharedPreferences = getSharedPreferences("PASS_PREF", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPreferences.getString("ACCOUNT_LIST", null)

        if (json != null) {
            val type = object : TypeToken<MutableList<Account>>() {}.type
            val savedList: MutableList<Account> = gson.fromJson(json, type)
            accountList.clear()
            for (account in savedList) {
                if (!account.password.startsWith("ENC:")) {
                    val encrypted = EncryptionHelper.encrypt(account.password)
                    accountList.add(
                        Account(account.name, account.username, encrypted)
                    )
                } else {
                    accountList.add(account)
                }
            }
            saveData()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val sharedPreferences = getSharedPreferences("AppPref", MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("IS_LOGGED_IN", false)

        if (!isLoggedIn) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

//        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddActivity::class.java)
            addLauncher.launch(intent)
        }

        rvPassword = findViewById<RecyclerView>(R.id.rvPassword)
        rvPassword.layoutManager = LinearLayoutManager(this)

        rvPassword.itemAnimator?.apply {
            addDuration = 250
            removeDuration = 250
            moveDuration = 250
        }

        loadData()
        if (accountList.isEmpty()) {
            accountList.addAll(
                listOf(
                    Account("Instagram", "user_ig", "pass_ig"),
                    Account("Gmail", "user_gmail", "pass_gmail"),
                    Account("Facebook", "user_fb", "pass_fb"),
                    Account("Twitter", "user_tw", "pass_tw"),
                    Account("Shopee", "user_shop", "pass_shop")
                )
            )
        }

        fullList.addAll(accountList)

        adapter = PasswordAdapter(accountList) { account ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("NAME", account.name)
            intent.putExtra("USERNAME", account.username)
            intent.putExtra("PASSWORD", account.password)
            intent.putExtra("POSITION", accountList.indexOf(account))
            addLauncher.launch(intent)
        }
        rvPassword.adapter = adapter

        val searchView = findViewById<SearchView>(R.id.searchView)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val filteredList = fullList.filter {
                    it.name.contains(newText ?: "", ignoreCase = true)
                }
                accountList.clear()
                accountList.addAll(filteredList)
                adapter.notifyDataSetChanged()

                return true
            }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                val sharedPreferences = getSharedPreferences("AppPref", MODE_PRIVATE)
                sharedPreferences.edit()
                    .putBoolean("IS_LOGGED_IN", false)
                    .apply()

                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}