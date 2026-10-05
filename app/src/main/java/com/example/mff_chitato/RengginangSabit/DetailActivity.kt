package com.example.mff_chitato.RengginangSabit

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val namaProduk = intent.getStringExtra("nama_produk")
        val hargaProduk = intent.getStringExtra("harga_produk")
        binding.tvNamaProduk.text = namaProduk
        binding.tvHargaProduk.text = hargaProduk
        binding.btnTambah.setOnClickListener {
            Toast.makeText(this, "$namaProduk ditambahkan", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}