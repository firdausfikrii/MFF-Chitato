package com.example.mff_chitato.Profile

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.databinding.FragmentEditProfileBinding
import kotlinx.coroutines.launch

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        val currentNama = sharedPref.getString("nama", "") ?: ""
        val currentNoHp = sharedPref.getString("no_hp", "") ?: ""
        val currentUsername = sharedPref.getString("username", "Guest") ?: "Guest"
        val currentPassword = sharedPref.getString("password", "") ?: ""

        binding.etEditNama.setText(currentNama)
        binding.etEditNoHp.setText(currentNoHp)
        binding.etEditUsername.setText(currentUsername)
        binding.etEditPassword.setText(currentPassword)

        // Username dipakai sebagai kunci data di Supabase, jadi tidak bisa diubah
        binding.etEditUsername.isEnabled = false

        // Ambil data akun yang sedang login dari Supabase sebelum boleh disimpan
        binding.btnSimpanProfile.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val user = SupabaseClient.apiService
                    .getUserByUsername("eq.$currentUsername")
                    .firstOrNull()
                if (user != null) {
                    binding.etEditNama.setText(user.nama)
                    binding.etEditNoHp.setText(user.noHp)
                    binding.etEditPassword.setText(user.password)
                    binding.btnSimpanProfile.isEnabled = true
                } else {
                    Toast.makeText(requireContext(), "Akun tidak ditemukan di server", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat data, periksa koneksi internet", Toast.LENGTH_SHORT).show()
            }
        }

        binding.toolbarEditProfile.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnSimpanProfile.setOnClickListener {
            val newNama = binding.etEditNama.text.toString().trim()
            val newNoHp = binding.etEditNoHp.text.toString().trim()
            val newPassword = binding.etEditPassword.text.toString().trim()

            if (newNama.isEmpty() || newNoHp.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(requireContext(), "Semua kolom inputan harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSimpanProfile.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val updated = SupabaseClient.apiService.updateUser(
                        "eq.$currentUsername",
                        mapOf(
                            "nama" to newNama,
                            "no_hp" to newNoHp,
                            "password" to newPassword
                        )
                    )

                    // Daftar kosong berarti tidak ada baris yang berubah di server
                    if (updated.isEmpty()) {
                        Toast.makeText(requireContext(), "Profil gagal diperbarui di server", Toast.LENGTH_SHORT).show()
                        binding.btnSimpanProfile.isEnabled = true
                        return@launch
                    }

                    // Data di HP hanya diubah setelah server berhasil, agar keduanya sama
                    sharedPref.edit()
                        .putString("nama", newNama)
                        .putString("no_hp", newNoHp)
                        .putString("password", newPassword)
                        .apply()

                    Toast.makeText(requireContext(), "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Gagal menyimpan, periksa koneksi internet", Toast.LENGTH_SHORT).show()
                    binding.btnSimpanProfile.isEnabled = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}