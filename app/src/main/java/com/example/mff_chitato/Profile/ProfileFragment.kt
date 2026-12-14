package com.example.mff_chitato.Profile

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.example.mff_chitato.AuthActivity
import com.example.mff_chitato.Basket.OrderHistoryFragment
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserData()

        // Menu 1: Edit Profil
        binding.btnMenuEditProfile.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, EditProfileFragment())
                .addToBackStack(null)
                .commit()
        }

        // Menu 2: Riwayat Pesanan
        binding.btnMenuOrderHistory.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, OrderHistoryFragment())
                .addToBackStack(null)
                .commit()
        }

        // Menu 3: Tentang Developer
        binding.btnMenuAboutDeveloper.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AboutDeveloperFragment())
                .addToBackStack(null)
                .commit()
        }

        // Menu: Website toko (WebView)
        binding.btnMenuWebsite.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        // Menu 4: Logout
        binding.btnMenuLogout.setOnClickListener {
            showLogoutDialog()
        }

        // WhatsApp Owner Button
        binding.btnWhatsApp.setOnClickListener {
            openWhatsAppOwner("6285351101349")
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    private fun loadUserData() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        val nama = sharedPref.getString("nama", null)
        val username = sharedPref.getString("username", "Guest") ?: "Guest"

        val displayName = if (!nama.isNullOrEmpty()) nama else username
        binding.tvProfileName.text = displayName
        binding.tvProfileUsername.text = "@$username"
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Logout")
            .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
            .setPositiveButton("Ya") { dialog, _ ->
                val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
                sharedPref.edit().remove("isLogin").apply()

                dialog.dismiss()
                val intent = Intent(requireContext(), AuthActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun openWhatsAppOwner(phoneNumber: String) {
        val message = "Halo Owner Rengginang Sabit, saya ingin bertanya mengenai produk."
        val url = "https://wa.me/$phoneNumber?text=${Uri.encode(message)}"
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())

        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Aplikasi WhatsApp tidak ditemukan di HP Anda.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}