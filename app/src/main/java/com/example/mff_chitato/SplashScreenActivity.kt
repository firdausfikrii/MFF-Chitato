package com.example.mff_chitato

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mff_chitato.Admin.AdminActivity
import com.example.mff_chitato.Onboard.OnboardActivity
import com.example.mff_chitato.databinding.ActivitySplashScreenBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            delay(2000)

            val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
            val isLogin = sharedPref.getBoolean("isLogin", false)
            val role = sharedPref.getString("role", "user") ?: "user"

            val intent = if (isLogin) {
                if (role.equals("admin", ignoreCase = true)) {
                    Intent(this@SplashScreenActivity, AdminActivity::class.java)
                } else {
                    Intent(this@SplashScreenActivity, BaseActivity::class.java)
                }
            } else {
                Intent(this@SplashScreenActivity, OnboardActivity::class.java)
            }
            startActivity(intent)
            finish()
        }
    }
}