package com.example.ecowaste.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.User
import com.example.ecowaste.databinding.FragmentProfilBinding
import com.example.ecowaste.util.FormatUtil
import com.example.ecowaste.util.PoinHelper
import com.example.ecowaste.util.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

/** Profil + tombol Ubah Nama Akun + tombol Logout (untuk user maupun admin). */
class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnLogout.setOnClickListener { konfirmasiLogout() }
        binding.btnRename.setOnClickListener { dialogRename() }
        muatProfil()
    }

    private fun muatProfil() {
        val ctx = requireContext()
        val session = SessionManager(ctx)
        val userId = session.getUserId()
        val db = EcoDatabase.getInstance(ctx)

        viewLifecycleOwner.lifecycleScope.launch {
            val user = db.userDao().getById(userId)
            val totalBerat = db.sampahDao().getTotalBerat(userId) ?: 0.0
            val totalPoin = db.sampahDao().getTotalPoin(userId) ?: 0
            val jumlah = db.sampahDao().getJumlahSetoran(userId)
            if (_binding == null) return@launch

            val admin = user?.role == User.ROLE_ADMIN
            binding.tvAvatar.text = (user?.nama ?: "?").take(1).uppercase()
            binding.tvNama.text = user?.nama ?: "-"
            binding.tvEmail.text = user?.email ?: "-"
            binding.tvBergabung.text = "Bergabung sejak ${user?.tanggalDaftar ?: "-"}"
            binding.tvJumlahSetoran.text = jumlah.toString()
            binding.tvBerat.text = FormatUtil.angka(totalBerat)
            binding.tvPoin.text = totalPoin.toString()
            binding.tvLevel.text = if (admin) "👑 Administrator" else "Level: ${PoinHelper.level(totalPoin)}"
            binding.boxStatProfil.visibility = if (admin) View.GONE else View.VISIBLE
        }
    }

    // Rename akun: simpan ke database + sesi, lalu segarkan tampilan
    private fun dialogRename() {
        val ctx = requireContext()
        val session = SessionManager(ctx)

        val til = TextInputLayout(ctx).apply {
            hint = "Nama lengkap baru"
            setPadding(48, 24, 48, 0)
        }
        val et = TextInputEditText(til.context).apply { setText(session.getNama()) }
        til.addView(et)

        MaterialAlertDialogBuilder(ctx)
            .setTitle("Ubah Nama Akun")
            .setView(til)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val baru = et.text.toString().trim()
                if (baru.length < 3) {
                    Toast.makeText(ctx, "Nama minimal 3 karakter", Toast.LENGTH_SHORT).show()
                } else {
                    viewLifecycleOwner.lifecycleScope.launch {
                        EcoDatabase.getInstance(ctx).userDao().updateNama(session.getUserId(), baru)
                        session.updateNama(baru)
                        (activity as? MainActivity)?.segarkanHeader()
                        Toast.makeText(ctx, "Nama berhasil diperbarui", Toast.LENGTH_SHORT).show()
                        muatProfil()
                    }
                }
            }
            .show()
    }

    // Logout: hapus sesi, lalu kembali ke halaman login
    private fun konfirmasiLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Keluar dari EcoWaste?")
            .setMessage("Kamu perlu masuk lagi untuk melihat data sampahmu.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ -> (requireActivity() as MainActivity).logout() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
