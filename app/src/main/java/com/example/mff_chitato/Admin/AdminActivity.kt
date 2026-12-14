package com.example.mff_chitato.Admin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mff_chitato.Adapter.LocationAdapter
import com.example.mff_chitato.Adapter.ProductAdapter
import com.example.mff_chitato.AuthActivity
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.Data.Model.LocationEntity
import com.example.mff_chitato.Data.Model.ProductEntity
import com.example.mff_chitato.Menu.DetailActivity
import com.example.mff_chitato.databinding.ActivityAdminBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding

    private var isProductTab = true
    private val productList = mutableListOf<ProductEntity>()
    private val locationList = mutableListOf<LocationEntity>()

    private var selectedImageUriString: String? = null
    private var tvSelectedImageStatus: TextView? = null

    // ActivityResultLauncher untuk memilih foto dari galeri HP
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // permission default
            }
            selectedImageUriString = uri.toString()
            tvSelectedImageStatus?.text = "Foto Galeri Terpilih"
            Toast.makeText(this, "Foto galeri berhasil dipilih!", Toast.LENGTH_SHORT).show()
        }
    }

    // ActivityResultLauncher untuk mengambil foto langsung dari CameraX
    private val cameraCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val uriStr = result.data?.getStringExtra("captured_image_uri")
            if (uriStr != null) {
                selectedImageUriString = uriStr
                tvSelectedImageStatus?.text = "Foto Kamera Terpilih"
                Toast.makeText(this, "Foto kamera berhasil diambil!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setSupportActionBar(binding.toolbarAdmin)

        loadProductsTab()

        binding.tabAdmin.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                isProductTab = tab.position == 0
                if (isProductTab) loadProductsTab() else loadLocationsTab()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}

            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.btnAddAdminItem.setOnClickListener {
            if (isProductTab) {
                showAddProductDialog()
            } else {
                showAddLocationDialog()
            }
        }

        binding.btnAdminLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Logout Admin")
                .setMessage("Apakah Anda yakin ingin keluar dari Dashboard Admin?")
                .setPositiveButton("Ya") { dialog, _ ->
                    val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
                    sharedPref.edit().remove("isLogin").apply()
                    dialog.dismiss()

                    val intent = Intent(this, AuthActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun loadProductsTab() {
        binding.tvAdminSectionTitle.text = "Daftar Katalog Produk"
        binding.rvAdminItems.visibility = View.VISIBLE
        binding.rvAdminItems.layoutManager = GridLayoutManager(this, 2)

        (binding.rvAdminItems.parent as? LinearLayout)?.let { parent ->
            parent.findViewWithTag<View>("location_list")?.let { parent.removeView(it) }
        }

        lifecycleScope.launch {
            try {
                val items = SupabaseClient.apiService.getProducts()
                productList.clear()
                productList.addAll(items)
            } catch (e: Exception) {
                if (productList.isEmpty()) {
                    productList.addAll(
                        listOf(
                            ProductEntity(id = 1, name = "Rengginang Original", price = "Rp25.000", imageUrl = "product_original"),
                            ProductEntity(id = 2, name = "Rengginang Pedas", price = "Rp28.000", imageUrl = "product_pedas")
                        )
                    )
                }
            }

            val adapter = ProductAdapter(
                productList = productList,
                onItemClick = { product ->
                    showProductOptionsDialog(product)
                },
                onDetailClick = { product ->
                    val intent = Intent(this@AdminActivity, DetailActivity::class.java)
                    intent.putExtra("nama_produk", product.name)
                    intent.putExtra("harga_produk", product.price)
                    intent.putExtra("foto_produk", product.imageUrl)
                    intent.putExtra("deskripsi_produk", product.description)
                    startActivity(intent)
                },
                onEditClick = { product ->
                    showProductOptionsDialog(product)
                }
            )
            binding.rvAdminItems.adapter = adapter
        }
    }

    private fun loadLocationsTab() {
        binding.tvAdminSectionTitle.text = "Daftar Lokasi Outlet"
        binding.rvAdminItems.visibility = View.VISIBLE
        binding.rvAdminItems.layoutManager = LinearLayoutManager(this)

        (binding.rvAdminItems.parent as? LinearLayout)?.let { parent ->
            parent.findViewWithTag<View>("location_list")?.let { parent.removeView(it) }
        }

        lifecycleScope.launch {
            try {
                val items = SupabaseClient.apiService.getLocations()
                locationList.clear()
                locationList.addAll(items)
            } catch (e: Exception) {
                if (locationList.isEmpty()) {
                    locationList.addAll(
                        listOf(
                            LocationEntity(id = 1, name = "Bolu Tipoek", address = "Panam, Pekanbaru", latitude = 0.436620, longitude = 101.457596),
                            LocationEntity(id = 2, name = "Bolu Menara B.B", address = "Sudirman, Pekanbaru", latitude = 0.486652, longitude = 101.494370)
                        )
                    )
                }
            }

            val adapter = LocationAdapter(
                locationList = locationList,
                isAdmin = true,
                onMapClick = { location ->
                    showLocationOptionsDialog(location)
                }
            )
            binding.rvAdminItems.adapter = adapter
        }
    }

    // FORM DIALOG: TAMBAH PRODUK + PEMILIHAN FOTO (GALERI / KAMERA)
    private fun showAddProductDialog() {
        selectedImageUriString = null

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 30)
        }

        val etName = EditText(this).apply { hint = "Nama Produk (contoh: Rengginang Keju)" }
        val etPrice = EditText(this).apply { hint = "Harga (contoh: Rp30.000)" }
        val etDesc = EditText(this).apply { hint = "Deskripsi Produk" }

        val tvStatus = TextView(this).apply {
            text = "Foto: Belum Dipilih (Menggunakan Gambar Default)"
            textSize = 12f
            setPadding(0, 16, 0, 8)
        }
        tvSelectedImageStatus = tvStatus

        val btnPickImage = Button(this).apply {
            text = "Pilih Foto dari Galeri"
            setOnClickListener {
                pickImageLauncher.launch("image/*")
            }
        }

        val btnCapturePhoto = Button(this).apply {
            text = "Ambil Foto via Kamera (CameraX)"
            setOnClickListener {
                cameraCaptureLauncher.launch(Intent(this@AdminActivity, CameraCaptureActivity::class.java))
            }
        }

        layout.addView(etName)
        layout.addView(etPrice)
        layout.addView(etDesc)
        layout.addView(tvStatus)
        layout.addView(btnPickImage)
        layout.addView(btnCapturePhoto)

        MaterialAlertDialogBuilder(this)
            .setTitle("Tambah Produk")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val name = etName.text.toString().trim()
                val price = etPrice.text.toString().trim()
                val desc = etDesc.text.toString().trim().ifEmpty { "Rengginang gurih renyah" }
                val localImgPath = selectedImageUriString ?: ""

                if (name.isNotEmpty() && price.isNotEmpty()) {
                    val newProduct = ProductEntity(
                        name = name,
                        price = price,
                        description = desc,
                        imageUrl = localImgPath.ifEmpty { null }
                    )

                    lifecycleScope.launch {
                        try {
                            SupabaseClient.apiService.addProduct(newProduct)
                            Toast.makeText(this@AdminActivity, "Produk berhasil disimpan!", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            productList.add(newProduct)
                            Toast.makeText(this@AdminActivity, "Produk tersimpan lokal!", Toast.LENGTH_SHORT).show()
                        }
                        loadProductsTab()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showProductOptionsDialog(product: ProductEntity) {
        val options = arrayOf("Edit Produk", "Hapus Produk")
        MaterialAlertDialogBuilder(this)
            .setTitle(product.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditProductDialog(product)
                    1 -> showDeleteProductDialog(product)
                }
            }
            .show()
    }

    // FORM DIALOG: EDIT PRODUK + PEMILIHAN FOTO (GALERI / KAMERA)
    private fun showEditProductDialog(product: ProductEntity) {
        selectedImageUriString = product.imageUrl

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 30)
        }

        val etName = EditText(this).apply { setText(product.name) }
        val etPrice = EditText(this).apply { setText(product.price) }
        val etDesc = EditText(this).apply { setText(product.description) }

        val tvStatus = TextView(this).apply {
            text = if (!product.imageUrl.isNullOrEmpty()) "Foto Lokal Terpilih" else "Foto: Belum Dipilih"
            textSize = 12f
            setPadding(0, 16, 0, 8)
        }
        tvSelectedImageStatus = tvStatus

        val btnPickImage = Button(this).apply {
            text = "Ubah Foto dari Galeri"
            setOnClickListener {
                pickImageLauncher.launch("image/*")
            }
        }

        val btnCapturePhoto = Button(this).apply {
            text = "Ambil Foto via Kamera (CameraX)"
            setOnClickListener {
                cameraCaptureLauncher.launch(Intent(this@AdminActivity, CameraCaptureActivity::class.java))
            }
        }

        layout.addView(etName)
        layout.addView(etPrice)
        layout.addView(etDesc)
        layout.addView(tvStatus)
        layout.addView(btnPickImage)
        layout.addView(btnCapturePhoto)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Produk (${product.name})")
            .setView(layout)
            .setPositiveButton("Update") { _, _ ->
                val newName = etName.text.toString().trim()
                val newPrice = etPrice.text.toString().trim()
                val newDesc = etDesc.text.toString().trim()
                val newImgUrl = selectedImageUriString ?: product.imageUrl ?: ""

                if (newName.isNotEmpty() && newPrice.isNotEmpty()) {
                    lifecycleScope.launch {
                        try {
                            val idFilter = "eq.${product.id ?: 1}"
                            val updateData = mapOf(
                                "name" to newName,
                                "price" to newPrice,
                                "description" to newDesc,
                                "image_url" to newImgUrl
                            )
                            SupabaseClient.apiService.updateProduct(idFilter, updateData)
                            Toast.makeText(this@AdminActivity, "Produk berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            val index = productList.indexOfFirst { it.id == product.id }
                            if (index != -1) {
                                productList[index] = product.copy(name = newName, price = newPrice, description = newDesc, imageUrl = newImgUrl)
                            }
                        }
                        loadProductsTab()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteProductDialog(product: ProductEntity) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Produk")
            .setMessage("Apakah Anda yakin ingin menghapus ${product.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val idFilter = "eq.${product.id ?: 1}"
                        SupabaseClient.apiService.deleteProduct(idFilter)
                        Toast.makeText(this@AdminActivity, "Produk berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        productList.remove(product)
                    }
                    loadProductsTab()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // FORM DIALOG: TAMBAH LOKASI OUTLET
    private fun showAddLocationDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 30)
        }

        val etName = EditText(this).apply { hint = "Nama Outlet (contoh: Bolu Tipoek Panam)" }
        val etAddress = EditText(this).apply { hint = "Alamat Lengkap" }
        val etHours = EditText(this).apply { hint = "Jam Operasional (contoh: 08.00 - 22.00 WIB)" }
        val etLat = EditText(this).apply { hint = "Latitude (contoh: 0.436620)" }
        val etLng = EditText(this).apply { hint = "Longitude (contoh: 101.457596)" }

        layout.addView(etName)
        layout.addView(etAddress)
        layout.addView(etHours)
        layout.addView(etLat)
        layout.addView(etLng)

        MaterialAlertDialogBuilder(this)
            .setTitle("Tambah Lokasi Outlet")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val name = etName.text.toString().trim()
                val address = etAddress.text.toString().trim()
                val hours = etHours.text.toString().trim().ifEmpty { "08.00 - 21.00 WIB" }
                val lat = etLat.text.toString().trim().toDoubleOrNull() ?: 0.436620
                val lng = etLng.text.toString().trim().toDoubleOrNull() ?: 101.457596

                if (name.isNotEmpty() && address.isNotEmpty()) {
                    val newLocation = LocationEntity(
                        name = name,
                        address = address,
                        hours = hours,
                        latitude = lat,
                        longitude = lng
                    )

                    lifecycleScope.launch {
                        try {
                            SupabaseClient.apiService.addLocation(newLocation)
                            Toast.makeText(this@AdminActivity, "Lokasi berhasil disimpan!", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            locationList.add(newLocation)
                            Toast.makeText(this@AdminActivity, "Lokasi tersimpan lokal!", Toast.LENGTH_SHORT).show()
                        }
                        loadLocationsTab()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showLocationOptionsDialog(location: LocationEntity) {
        val options = arrayOf("Hapus Lokasi")
        MaterialAlertDialogBuilder(this)
            .setTitle(location.name)
            .setItems(options) { _, which ->
                if (which == 0) {
                    lifecycleScope.launch {
                        try {
                            val idFilter = "eq.${location.id ?: 1}"
                            SupabaseClient.apiService.deleteLocation(idFilter)
                            Toast.makeText(this@AdminActivity, "Lokasi berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            locationList.remove(location)
                        }
                        loadLocationsTab()
                    }
                }
            }
            .show()
    }
}