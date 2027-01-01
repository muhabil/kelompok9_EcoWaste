package com.example.ecowaste.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.ecowaste.R
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.databinding.FragmentHomeBinding
import com.example.ecowaste.util.ChartData
import com.example.ecowaste.util.FormatUtil
import com.example.ecowaste.util.PoinHelper
import com.example.ecowaste.util.SessionManager
import kotlinx.coroutines.launch

/**
 * Beranda user: total sampah & poin, level, menu cepat,
 * tips harian, penjelasan SDGs, dan alur pengolahan sampah.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val tips = listOf(
        "Bilas botol plastik sebelum disetor. Sampah yang bersih lebih mudah didaur ulang.",
        "Bawa tas belanja sendiri. Satu tas kain bisa menggantikan ratusan kantong plastik.",
        "Kompos sisa sayur dan buah di rumah, hasilnya jadi pupuk gratis untuk tanaman.",
        "Pipihkan kaleng dan kardus agar hemat ruang saat diangkut.",
        "Baterai bekas termasuk B3. Jangan dicampur dengan sampah biasa.",
        "Pisahkan sampah basah dan kering. Kertas yang basah sulit didaur ulang.",
        "Pakai botol minum isi ulang. Mengurangi sampah lebih baik daripada mendaur ulang."
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager(requireContext())
        binding.tvSapaan.text = "Halo, ${session.getNama().substringBefore(" ")}! 👋"
        binding.tvTips.text = tips[(System.currentTimeMillis() / 86_400_000L % tips.size).toInt()]

        SdgBinder.bind(binding.sdgSection)

        val main = requireActivity() as MainActivity
        binding.menuSetor.setOnClickListener {
            startActivity(Intent(requireContext(), FormSampahActivity::class.java))
        }
        binding.menuRiwayat.setOnClickListener { main.tampilkan(R.id.nav_riwayat) }
        binding.menuStatistik.setOnClickListener { main.tampilkan(R.id.nav_statistik) }
        binding.menuEdukasi.setOnClickListener { main.tampilkan(R.id.nav_edukasi) }

        // Pantau data milik user ini; setiap ada perubahan, ringkasan ikut diperbarui
        val userId = session.getUserId()
        val dao = EcoDatabase.getInstance(requireContext()).sampahDao()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.observeByUser(userId).collect { daftar ->
                    val totalBerat = dao.getTotalBerat(userId) ?: 0.0
                    val totalPoin = dao.getTotalPoin(userId) ?: 0
                    tampilkan(totalBerat, totalPoin, daftar.size, ChartData.streak(daftar))
                }
            }
        }
    }

    private fun tampilkan(totalBerat: Double, totalPoin: Int, jumlah: Int, streak: Int) {
        if (_binding == null) return
        binding.tvTotalBerat.text = "${FormatUtil.angka(totalBerat)} kg"
        binding.tvTotalPoin.text = totalPoin.toString()
        binding.tvJumlahSetoran.text = "$jumlah"
        binding.tvStreak.text = "$streak hari"

        // Level dan progress menuju level berikutnya
        val target = PoinHelper.targetLevel(totalPoin)
        val persen = if (target == 0) 100 else (totalPoin * 100 / target).coerceAtMost(100)
        binding.tvLevel.text = PoinHelper.level(totalPoin)
        binding.progressLevel.setProgressCompat(persen, true)
        binding.tvLevelInfo.text = if (totalPoin >= 500) {
            "Level tertinggi tercapai"
        } else {
            "$totalPoin / $target poin menuju ${PoinHelper.levelBerikutnya(totalPoin)}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
