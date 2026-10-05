package com.example.mff_chitato.RengginangSabit

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.ActivityMenuBinding

class MenuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMenuBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.cardOriginal.setOnClickListener {
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("nama_produk", "Rengginang Original")
            intent.putExtra("harga_produk", "Rp25.000")
            startActivity(intent)
        }
        binding.cardPedas.setOnClickListener {

            val intent = Intent(this, DetailActivity::class.java)

            intent.putExtra("nama_produk", "Rengginang Pedas")
            intent.putExtra("harga_produk", "Rp28.000")

            startActivity(intent)
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}