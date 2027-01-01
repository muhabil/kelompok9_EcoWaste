package com.example.ecowaste.util

import android.graphics.Color
import kotlin.math.roundToInt

/**
 * Aturan poin EcoWaste.
 *
 *   poin = berat (kg) x poin per kg   (dibulatkan ke bilangan bulat)
 *
 * Semua jenis sampah, poin per kg, dan warna labelnya dikumpulkan di sini
 * agar form, daftar, detail, dan halaman edukasi memakai data yang sama.
 */
object PoinHelper {

    data class JenisSampah(
        val nama: String,
        val poinPerKg: Int,
        val warna: String
    )

    val daftarJenis = listOf(
        JenisSampah("Plastik", 10, "#3B82F6"),
        JenisSampah("Kertas", 5, "#C98B4B"),
        JenisSampah("Logam", 15, "#64748B"),
        JenisSampah("Kaca", 8, "#14B8A6"),
        JenisSampah("Organik", 3, "#65A30D"),
        JenisSampah("Elektronik", 25, "#8B5CF6")
    )

    val namaJenis: List<String>
        get() = daftarJenis.map { it.nama }

    private fun cari(nama: String): JenisSampah? =
        daftarJenis.firstOrNull { it.nama == nama }

    fun poinPerKg(jenis: String): Int = cari(jenis)?.poinPerKg ?: 0

    fun warna(jenis: String): Int =
        Color.parseColor(cari(jenis)?.warna ?: "#9CA3AF")

    /** Rumus utama: menghitung poin dari jenis dan berat. */
    fun hitungPoin(jenis: String, beratKg: Double): Int =
        (beratKg * poinPerKg(jenis)).roundToInt()

    // ---------- Level pengguna ----------

    fun level(totalPoin: Int): String = when {
        totalPoin >= 500 -> "Pahlawan Bumi"
        totalPoin >= 100 -> "Pejuang Hijau"
        else -> "Pemula Hijau"
    }

    fun levelBerikutnya(totalPoin: Int): String = when {
        totalPoin >= 500 -> ""
        totalPoin >= 100 -> "Pahlawan Bumi"
        else -> "Pejuang Hijau"
    }

    /** Batas poin untuk naik ke level berikutnya (dipakai untuk progress bar). */
    fun targetLevel(totalPoin: Int): Int = when {
        totalPoin >= 500 -> totalPoin
        totalPoin >= 100 -> 500
        else -> 100
    }
}
