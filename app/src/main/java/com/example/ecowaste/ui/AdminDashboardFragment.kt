package com.example.ecowaste.ui

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.Sampah
import com.example.ecowaste.data.TotalJenis
import com.example.ecowaste.data.User
import com.example.ecowaste.databinding.FragmentAdminDashboardBinding
import com.example.ecowaste.util.ChartData
import com.example.ecowaste.util.FormatUtil
import com.example.ecowaste.util.PoinHelper
import com.example.ecowaste.util.SeedData
import com.example.ecowaste.util.Simulator
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Dashboard admin. Semua angka dan grafik memantau database lewat Flow,
 * jadi saat user (atau simulasi) menambah setoran, tampilan ini ikut berubah.
 */
class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!

    private var jumlahSebelumnya = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        val db = EcoDatabase.getInstance(ctx)

        binding.lineAdmin.satuan = "setoran"
        binding.lineAdmin.labelSetiap = 2
        kedipkanTitikLive()
        aturSimulasi()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    db.sampahDao().observeAll(),
                    db.userDao().observeAll(),
                    db.sampahDao().observeTotalPerJenis(),
                    db.sampahDao().observeTotalBeratSemua(),
                    db.sampahDao().observeTotalPoinSemua()
                ) { sampah, users, perJenis, berat, poin ->
                    Data(sampah, users, perJenis, berat ?: 0.0, poin ?: 0)
                }.collect { tampilkan(it) }
            }
        }
    }

    private class Data(
        val sampah: List<Sampah>,
        val users: List<User>,
        val perJenis: List<TotalJenis>,
        val totalBerat: Double,
        val totalPoin: Int
    )

    private fun tampilkan(d: Data) {
        if (_binding == null) return
        val namaUser = d.users.associate { it.id to it.nama }
        val aktif = d.sampah.map { it.userId }.toSet().size

        binding.kpiSetoran.text = "📦 ${d.sampah.size}"
        binding.kpiBerat.text = "⚖️ ${FormatUtil.angka(d.totalBerat)} kg"
        binding.kpiPoin.text = "⭐ ${d.totalPoin}"
        binding.kpiUser.text = "👥 $aktif"

        // Efek "membesar sebentar" saat ada data baru
        if (jumlahSebelumnya != -1 && d.sampah.size != jumlahSebelumnya) {
            for (v in listOf(binding.kpiSetoran, binding.kpiBerat, binding.kpiPoin, binding.kpiUser)) pop(v)
        }
        jumlahSebelumnya = d.sampah.size

        // Donat komposisi (dari query GROUP BY)
        val urut = PoinHelper.namaJenis
        val nilai = urut.map { n -> d.perJenis.firstOrNull { it.jenis == n }?.total ?: 0.0 }
        val warna = urut.map { PoinHelper.warna(it) }
        binding.donutAdmin.teksAtas = FormatUtil.angka(d.totalBerat)
        binding.donutAdmin.teksBawah = "kg total"
        binding.donutAdmin.setData(nilai.map { it.toFloat() }, warna)
        SdgBinder.isiLegenda(binding.legendAdmin, layoutInflater, urut, nilai, warna)

        // Batang & garis
        val (lb, nb) = ChartData.beratPerHari(d.sampah, 7, "EEE")
        binding.barAdmin.setData(lb, nb)
        val (lg, ng) = ChartData.jumlahPerHari(d.sampah, 14, "dd")
        binding.lineAdmin.setData(lg, ng)

        // Insight otomatis
        val terbanyak = urut.indices.maxByOrNull { nilai[it] }
        val sb = StringBuilder()
        if (terbanyak != null && d.totalBerat > 0) {
            sb.append("• Jenis terbanyak: ${urut[terbanyak]} (${(nilai[terbanyak] / d.totalBerat * 100).toInt()}% dari total berat).\n")
        }
        sb.append("• Hari ini ada ${ChartData.setoranHariIni(d.sampah)} setoran dengan total ${FormatUtil.angka(ChartData.beratHariIni(d.sampah))} kg.\n")
        val co2 = d.sampah.sumOf { it.berat * co2PerKg(it.jenis) }
        sb.append("• Estimasi CO₂ yang dihemat: ${FormatUtil.angka(co2)} kg.")
        binding.tvInsight.text = sb.toString()

        // Top 5 pengguna berdasarkan poin
        val top = d.sampah.groupBy { it.userId }
            .map { (id, list) -> Triple(namaUser[id] ?: "Pengguna", list.sumOf { it.poin }, list.size) }
            .sortedByDescending { it.second }
            .take(5)
        binding.tvTop5.text = if (top.isEmpty()) "Belum ada data." else
            top.mapIndexed { i, t -> "${i + 1}. ${t.first} — ${t.second} poin (${t.third} setoran)" }.joinToString("\n")

        // Aktivitas terbaru
        binding.tvFeed.text = if (d.sampah.isEmpty()) "Belum ada aktivitas." else
            d.sampah.take(6).joinToString("\n") {
                "• ${FormatUtil.jam(it.waktu)}  ${namaUser[it.userId] ?: "Pengguna"} setor ${it.jenis} ${FormatUtil.angka(it.berat)} kg (+${it.poin})"
            }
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

    private fun pop(v: TextView) {
        v.animate().scaleX(1.12f).scaleY(1.12f).setDuration(120).withEndAction {
            v.animate().scaleX(1f).scaleY(1f).setDuration(160).start()
        }.start()
    }

    private fun kedipkanTitikLive() {
        ObjectAnimator.ofFloat(binding.dotLive, View.ALPHA, 1f, 0.2f).apply {
            duration = 700
            repeatMode = ObjectAnimator.REVERSE
            repeatCount = ObjectAnimator.INFINITE
            start()
        }
    }

    private fun aturSimulasi() {
        val ctx = requireContext()

        // Keadaan awal mengikuti simulator yang mungkin sudah berjalan
        binding.switchSim.isChecked = Simulator.berjalan
        perbaruiStatus()
        when (Simulator.intervalMs) {
            3000L -> binding.rbLambat.isChecked = true
            800L -> binding.rbCepat.isChecked = true
            else -> binding.rbNormal.isChecked = true
        }

        binding.switchSim.setOnCheckedChangeListener { _, aktif ->
            if (aktif) Simulator.mulai(ctx) else Simulator.berhenti()
            perbaruiStatus()
        }
        binding.rgKecepatan.setOnCheckedChangeListener { _, id ->
            Simulator.intervalMs = when (id) {
                binding.rbLambat.id -> 3000L
                binding.rbCepat.id -> 800L
                else -> 2000L
            }
            perbaruiStatus()
        }
        binding.btnTambahSim.setOnClickListener { Simulator.tambahSatu(ctx) }
        binding.btnReset.setOnClickListener {
            MaterialAlertDialogBuilder(ctx)
                .setTitle("Reset semua data ke 0?")
                .setMessage("Semua setoran (termasuk yang diinput user) akan dihapus dan angka kembali ke 0. Akun tidak ikut terhapus.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Reset") { _, _ ->
                    Simulator.berhenti()
                    binding.switchSim.isChecked = false
                    viewLifecycleOwner.lifecycleScope.launch { SeedData.reset(ctx) }
                }
                .show()
        }
    }

    private fun perbaruiStatus() {
        binding.tvSimStatus.text = if (Simulator.berjalan)
            "Berjalan: data baru masuk tiap ${Simulator.intervalMs / 1000.0} detik"
        else "Nyalakan untuk melihat grafik berubah langsung"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
