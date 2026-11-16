package com.example.mff_chitato.Onboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.mff_chitato.AuthActivity
import com.example.mff_chitato.BaseActivity
import com.example.mff_chitato.databinding.ActivityOnboardBinding

class OnboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOnboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fragments = listOf(
            Onboard1Fragment(),
            Onboard2Fragment(),
            Onboard3Fragment()
        )

        val adapter = OnboardAdapter(this, fragments)
        binding.vpOnboard.adapter = adapter
        binding.dotsIndicator.attachTo(binding.vpOnboard)

        binding.vpOnboard.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position == fragments.size - 1) {
                    binding.btnNext.text = "Mulai"
                } else {
                    binding.btnNext.text = "Lanjut"
                }
            }
        })

        binding.btnSkip.setOnClickListener {
            finishOnboarding()
        }

        binding.btnNext.setOnClickListener {
            val currentItem = binding.vpOnboard.currentItem
            if (currentItem < fragments.size - 1) {
                binding.vpOnboard.currentItem = currentItem + 1
            } else {
                finishOnboarding()
            }
        }
    }

    private fun finishOnboarding() {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val isLogin = sharedPref.getBoolean("isLogin", false)

        val intent = if (isLogin) {
            Intent(this, BaseActivity::class.java)
        } else {
            Intent(this, AuthActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}