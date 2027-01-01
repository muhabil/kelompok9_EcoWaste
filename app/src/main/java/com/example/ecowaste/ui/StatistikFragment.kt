package com.example.ecowaste.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.Sampah
import com.example.ecowaste.databinding.FragmentStatistikBinding
import com.example.ecowaste.util.ChartData
import com.example.ecowaste.util.FormatUtil
import com.example.ecowaste.util.PoinHelper
import com.example.ecowaste.util.SessionManager
import kotlinx.coroutines.launch

/** Statistik pribadi user: grafik donat, batang, garis, dan lencana. */
class StatistikFragment : Fragment() {

    private var _binding: FragmentStatistikBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStatistikBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val userId = SessionManager(requireContext()).getUserId()
        val dao = EcoDatabase.getInstance(requireContext()).sampahDao()

        binding.lineUser.satuan = "poin"
        binding.lineUser.labelSetiap = 2

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.observeByUser(userId).collect { tampilkan(it) }
            }
        }
    }

    private fun tampilkan(data: List<Sampah>) {
        if (_binding == null) return
        val totalBerat = data.sumOf { it.berat }
        val totalPoin = data.sumOf { it.poin }
        val co2 = data.sumOf { it.berat * co2PerKg(it.jenis) }

        binding.tvStTotalBerat.text = "${FormatUtil.angka(totalBerat)} kg"
        binding.tvStPoin.text = "$totalPoin"
        binding.tvStCo2.text = "${FormatUtil.angka(co2)} kg"

        // Donat komposisi
        val perJenis = ChartData.beratPerJenis(data).filter { it.second > 0 }
        binding.tvDonutKosong.visibility = if (perJenis.isEmpty()) View.VISIBLE else View.GONE
        binding.donutUser.teksAtas = FormatUtil.angka(totalBerat)
        binding.donutUser.teksBawah = "kg total"
        binding.donutUser.setData(perJenis.map { it.second.toFloat() }, perJenis.map { PoinHelper.warna(it.first) })
        SdgBinder.isiLegenda(
            binding.legendUser, layoutInflater,
            perJenis.map { it.first }, perJenis.map { it.second }, perJenis.map { PoinHelper.warna(it.first) }
        )

        // Batang 7 hari & garis poin 14 hari
        val (lb, nb) = ChartData.beratPerHari(data, 7, "EEE")
        binding.barUser.setData(lb, nb)
        val (lp, np) = ChartData.poinKumulatif(data, 14, "dd")
        binding.lineUser.setData(lp, np)

        binding.tvLencana.text = lencana(data, totalPoin)
    }

    private fun co2PerKg(jenis: String): Double = when (jenis) {
        "Plastik" -> 1.5
        "Kertas" -> 1.0
        "Logam" -> 4.0
        "Kaca" -> 0.3
        "Organik" -> 0.5
        "Elektronik" -> 2.0
        else -> 0.0
    }

    private fun lencana(data: List<Sampah>, poin: Int): String {
        val jenisBerbeda = data.map { it.jenis }.toSet().size
        val daftar = listOf(
            Triple("🌱 Langkah Pertama", "Setor sampah pertama", data.isNotEmpty()),
            Triple("📦 Kolektor", "Minimal 5 kali setoran", data.size >= 5),
            Triple("🎯 Serba Bisa", "Setor ke-6 jenis sampah", jenisBerbeda >= 6),
            Triple("⭐ Seratus Poin", "Raih 100 poin", poin >= 100),
            Triple("🔥 Rajin 3 Hari", "Setor 3 hari berturut-turut", ChartData.streak(data) >= 3),
            Triple("🌍 Pahlawan Bumi", "Raih 500 poin", poin >= 500)
        )
        return daftar.joinToString("\n") { (nama, syarat, buka) ->
            if (buka) "✅ $nama" else "🔒 $nama  ($syarat)"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
