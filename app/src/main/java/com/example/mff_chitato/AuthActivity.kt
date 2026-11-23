package com.example.mff_chitato

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mff_chitato.Admin.AdminActivity
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.databinding.ActivityAuthBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Login Gagal")
                    .setMessage("Username dan Password tidak boleh kosong!")
                    .setPositiveButton("OK") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
                return@setOnClickListener
            }

            val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
            val editor = sharedPref.edit()

            // 1. AKSES ADMIN: Username = admin & Password = admin
            if (username.equals("admin", ignoreCase = true) && password.equals("admin", ignoreCase = true)) {
                editor.putBoolean("isLogin", true)
                editor.putString("role", "admin")
                editor.putString("username", "admin")
                editor.apply()

                val intent = Intent(this, AdminActivity::class.java)
                startActivity(intent)
                finish()
                return@setOnClickListener
            }

            // 2. AKSES USER BIASA (Cek Lokal SharedPreferences + Remote Supabase 'users')
            lifecycleScope.launch {
                val savedUsername = sharedPref.getString("username", null)
                val savedPassword = sharedPref.getString("password", null)

                val isRule1Valid = (username == password)
                val isRule2Valid = (!savedUsername.isNullOrEmpty() &&
                        !savedPassword.isNullOrEmpty() &&
                        username == savedUsername &&
                        password == savedPassword)

                var isSupabaseValid = false
                try {
                    // Cek akun terdaftar di Database Supabase 'users'
                    val usersFromSupabase = SupabaseClient.apiService.getUserByUsername("eq.$username")
                    if (usersFromSupabase.isNotEmpty()) {
                        val matchedUser = usersFromSupabase.first()
                        if (matchedUser.password == password) {
                            isSupabaseValid = true
                        }
                    }
                } catch (e: Exception) {
                    // Fallback jika offline
                }

                if (isRule1Valid || isRule2Valid || isSupabaseValid) {
                    editor.putBoolean("isLogin", true)
                    editor.putString("role", "user")
                    editor.putString("username", username)
                    editor.putString("password", password)
                    editor.apply()

                    val intent = Intent(this@AuthActivity, BaseActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    MaterialAlertDialogBuilder(this@AuthActivity)
                        .setTitle("Login Gagal")
                        .setMessage("Username dan password salah, ingin coba kembali?")
                        .setPositiveButton("Ya") { dialog, _ ->
                            dialog.dismiss()
                        }
                        .setNegativeButton("Tidak") { dialog, _ ->
                            dialog.dismiss()
                        }
                        .show()
                }
            }
        }

        binding.tvRegister.setOnClickListener {
            val intent = Intent(this, RegisActivity::class.java)
            startActivity(intent)
        }
    }
}