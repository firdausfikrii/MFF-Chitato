package com.example.mff_chitato.Basket

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mff_chitato.databinding.FragmentCheckoutBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class CheckoutFragment : Fragment() {

    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_SUBTOTAL = "arg_subtotal"

        fun newInstance(subtotal: Int): CheckoutFragment {
            val fragment = CheckoutFragment()
            val args = Bundle().apply {
                putInt(ARG_SUBTOTAL, subtotal)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val subtotal = arguments?.getInt(ARG_SUBTOTAL, 0) ?: 0
        val shipping = if (subtotal > 0) 10000 else 0
        val total = subtotal + shipping

        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        binding.tvCheckoutSubtotal.text = formatter.format(subtotal).replace(",00", "")
        binding.tvCheckoutShipping.text = formatter.format(shipping).replace(",00", "")
        binding.tvCheckoutTotal.text = formatter.format(total).replace(",00", "")

        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        val savedNoHp = sharedPref.getString("no_hp", "") ?: ""
        if (savedNoHp.isNotEmpty()) {
            binding.etAlamat.setText("Jl. HR. Soebrantas No. 12, Pekanbaru (HP: $savedNoHp)")
        }

        binding.toolbarCheckout.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnConfirmPayment.setOnClickListener {
            val alamat = binding.etAlamat.text.toString().trim()
            if (alamat.isEmpty()) {
                Toast.makeText(requireContext(), "Alamat pengiriman harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedPayment = when (binding.rgPaymentMethod.checkedRadioButtonId) {
                binding.rbTransferBank.id -> "Transfer Bank"
                binding.rbEWallet.id -> "E-Wallet & QRIS"
                else -> "COD (Bayar di Tempat)"
            }

            val formattedTotal = formatter.format(total).replace(",00", "")

            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Pesanan Berhasil Disimpan!")
                .setMessage("Terima kasih! Pesanan sebesar $formattedTotal telah diterima dengan metode pembayaran $selectedPayment.\n\nPesanan akan segera diproses oleh seller.")
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                    parentFragmentManager.popBackStack()
                }
                .setCancelable(false)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}