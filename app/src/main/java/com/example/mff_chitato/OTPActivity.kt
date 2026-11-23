package com.example.mff_chitato

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.Data.Model.UserModel
import com.example.mff_chitato.databinding.ActivityOtpactivityBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class OTPActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpactivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOtpactivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nama = intent.getStringExtra("EXTRA_NAMA") ?: ""
        val noHp = intent.getStringExtra("EXTRA_NO_HP") ?: ""
        val username = intent.getStringExtra("EXTRA_USERNAME") ?: ""
        val password = intent.getStringExtra("EXTRA_PASSWORD") ?: ""

        if (noHp.isNotEmpty()) {
            binding.tvOtpInfo.text = "Gunakan nomor HP Anda sebagai Kode OTP"
        }

        binding.btnVerify.setOnClickListener {
            val inputOtp = binding.etOTP.text.toString().trim()

            if (inputOtp.isNotEmpty() && inputOtp == noHp) {
                // 1. Simpan data pendaftaran ke SharedPreferences
                val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.putString("nama", nama)
                editor.putString("no_hp", noHp)
                editor.putString("username", username)
                editor.putString("password", password)
                editor.apply()

                // 2. Insert data pendaftaran ke Supabase Tabel 'users'
                lifecycleScope.launch {
                    try {
                        val newUser = UserModel(
                            nama = nama,
                            noHp = noHp,
                            username = username,
                            password = password
                        )
                        SupabaseClient.apiService.registerUser(newUser)
                        Toast.makeText(this@OTPActivity, "User berhasil didaftarkan!", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        // Jika Supabase URL belum diatur, data tetap tersimpan secara lokal
                    }

                    showSuccessDialog()
                }
            } else {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Verifikasi Gagal")
                    .setMessage("Kode OTP yang diinputkan salah ataupun kosong!")
                    .setPositiveButton("Coba Lagi") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .setCancelable(true)
                    .show()
            }
        }
    }

    private fun showSuccessDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Verifikasi Berhasil")
            .setMessage("Data registrasi berhasil disimpan! Silakan login kembali dengan akun Anda.")
            .setPositiveButton("OK") { _, _ ->
                val intent = Intent(this, AuthActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(intent)
                finish()
            }
            .setCancelable(false)
            .show()
    }
}