package com.example.mff_chitato.Menu

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.Data.Model.OrderEntity
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.ActivityDetailBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val namaProduk = intent.getStringExtra("nama_produk") ?: "Rengginang Original"
        val hargaProduk = intent.getStringExtra("harga_produk") ?: "Rp25.000"
        val fotoProduk = intent.getStringExtra("foto_produk")
        val deskripsiProduk = intent.getStringExtra("deskripsi_produk") ?: "Rengginang renyah dengan cita rasa tradisional Nusantara."

        binding.tvNamaProduk.text = namaProduk
        binding.tvHargaProduk.text = hargaProduk
        binding.tvDeskripsiProduk.text = deskripsiProduk

        // CEK ROLE DI SHARED PREFERENCES: JIKA ADMIN, SEMBUNYIKAN TOMBOL TAMBAH KE KERANJANG
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val role = sharedPref.getString("role", "user") ?: "user"
        val isAdmin = role.equals("admin", ignoreCase = true)

        if (isAdmin) {
            binding.btnTambah.visibility = View.GONE
        } else {
            binding.btnTambah.visibility = View.VISIBLE
        }

        // MEMUAT GAMBAR FOTO DENGAN TEPAT (URI LOKAL / DRAWABLE)
        if (!fotoProduk.isNullOrEmpty()) {
            if (fotoProduk.startsWith("content://") || fotoProduk.startsWith("file://")) {
                try {
                    binding.imgProduk.setImageURI(Uri.parse(fotoProduk))
                } catch (e: Exception) {
                    binding.imgProduk.setImageResource(R.drawable.product_detail)
                }
            } else {
                val resId = resources.getIdentifier(fotoProduk, "drawable", packageName)
                if (resId != 0) {
                    binding.imgProduk.setImageResource(resId)
                } else {
                    binding.imgProduk.setImageResource(getDefaultDrawable(namaProduk))
                }
            }
        } else {
            binding.imgProduk.setImageResource(getDefaultDrawable(namaProduk))
        }

        // TAMBAH PESANAN KE SUPABASE (JIKA PRODUK SUDAH ADA ➔ UPDATE JUMLAH QUANTITY)
        binding.btnTambah.setOnClickListener {
            val activeUsername = sharedPref.getString("username", "Guest") ?: "Guest"

            // Cegah tombol diklik dua kali selagi pesanan masih disimpan
            binding.btnTambah.isEnabled = false

            lifecycleScope.launch {
                try {
                    val userOrders = SupabaseClient.apiService.getOrdersByUser("eq.$activeUsername")
                    val existingOrder = userOrders.find { it.productName.equals(namaProduk, ignoreCase = true) }

                    if (existingOrder != null) {
                        // PRODUK SUDAH ADA DI KERANJANG ➔ HANYA BERTAMBAH JUMLAHNYA (QUANTITY + 1)
                        val newQty = existingOrder.quantity + 1
                        val idFilter = "eq.${existingOrder.id ?: 1}"
                        val updateData = mapOf("quantity" to newQty.toString())
                        SupabaseClient.apiService.updateOrder(idFilter, updateData)
                        tampilkanSnackbarBerhasil("Jumlah $namaProduk bertambah menjadi $newQty di Keranjang!")
                    } else {
                        // PRODUK BELUM ADA DI KERANJANG ➔ BUAT PESANAN BARU
                        val newOrder = OrderEntity(
                            userUsername = activeUsername,
                            productName = namaProduk,
                            quantity = 1,
                            totalPrice = hargaProduk,
                            status = "Diproses",
                            imageUrl = fotoProduk
                        )
                        SupabaseClient.apiService.addOrder(newOrder)
                        tampilkanSnackbarBerhasil("$namaProduk ditambahkan ke Keranjang")
                    }
                } catch (e: Exception) {
                    Snackbar.make(binding.root, "Gagal menambahkan $namaProduk. Periksa koneksi Anda.", Snackbar.LENGTH_LONG).show()
                }
                binding.btnTambah.isEnabled = true
            }
        }
    }

    // Snackbar tetap tampil sampai pengguna menekan OK, lalu kembali ke halaman sebelumnya
    private fun tampilkanSnackbarBerhasil(pesan: String) {
        Snackbar.make(binding.root, pesan, Snackbar.LENGTH_INDEFINITE)
            .setAction("OK") { finish() }
            .show()
    }

    private fun getDefaultDrawable(nama: String): Int {
        return when {
            nama.contains("Original", ignoreCase = true) -> R.drawable.product_original
            nama.contains("Pedas", ignoreCase = true) -> R.drawable.product_pedas
            nama.contains("Terasi", ignoreCase = true) -> R.drawable.product_terasi
            else -> R.drawable.product_detail
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}