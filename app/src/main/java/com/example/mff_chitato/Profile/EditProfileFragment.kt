package com.example.mff_chitato.Profile

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mff_chitato.databinding.FragmentEditProfileBinding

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

            val editor = sharedPref.edit()
            editor.putString("nama", newNama)
            editor.putString("no_hp", newNoHp)
            editor.putString("password", newPassword)
            editor.apply()

            Toast.makeText(requireContext(), "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}