package com.example.ecowaste.util

import com.example.ecowaste.data.Sampah
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Fungsi pengolah data untuk grafik (dipakai tampilan user dan admin). */
object ChartData {

    private const val SEHARI = 24L * 60 * 60 * 1000
    private val localeId: Locale = Locale.forLanguageTag("id-ID")

    fun awalHari(waktu: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = waktu
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    /** Berat (kg) per hari untuk [hari] hari terakhir, urut dari terlama ke hari ini. */
    fun beratPerHari(data: List<Sampah>, hari: Int, pola: String): Pair<List<String>, List<Float>> {
        val fmt = SimpleDateFormat(pola, localeId)
        val today = awalHari(System.currentTimeMillis())
        val label = ArrayList<String>()
        val nilai = ArrayList<Float>()
        for (mundur in hari - 1 downTo 0) {
            val mulai = today - mundur * SEHARI
            label.add(fmt.format(Date(mulai)))
            nilai.add(data.filter { it.waktu >= mulai && it.waktu < mulai + SEHARI }.sumOf { it.berat }.toFloat())
        }
        return Pair(label, nilai)
    }

    /** Jumlah setoran per hari. */
    fun jumlahPerHari(data: List<Sampah>, hari: Int, pola: String): Pair<List<String>, List<Float>> {
        val fmt = SimpleDateFormat(pola, localeId)
        val today = awalHari(System.currentTimeMillis())
        val label = ArrayList<String>()
        val nilai = ArrayList<Float>()
        for (mundur in hari - 1 downTo 0) {
            val mulai = today - mundur * SEHARI
            label.add(fmt.format(Date(mulai)))
            nilai.add(data.count { it.waktu >= mulai && it.waktu < mulai + SEHARI }.toFloat())
        }
        return Pair(label, nilai)
    }

    /** Total poin yang menumpuk dari hari ke hari. */
    fun poinKumulatif(data: List<Sampah>, hari: Int, pola: String): Pair<List<String>, List<Float>> {
        val fmt = SimpleDateFormat(pola, localeId)
        val today = awalHari(System.currentTimeMillis())
        val label = ArrayList<String>()
        val nilai = ArrayList<Float>()
        for (mundur in hari - 1 downTo 0) {
            val mulai = today - mundur * SEHARI
            label.add(fmt.format(Date(mulai)))
            nilai.add(data.filter { it.waktu < mulai + SEHARI }.sumOf { it.poin }.toFloat())
        }
        return Pair(label, nilai)
    }

    /** Berat per jenis (urutan sama dengan PoinHelper.daftarJenis). */
    fun beratPerJenis(data: List<Sampah>): List<Pair<String, Double>> =
        PoinHelper.namaJenis.map { nama -> nama to data.filter { it.jenis == nama }.sumOf { it.berat } }

    /** Berapa hari berturut-turut (sampai hari ini/kemarin) ada setoran. */
    fun streak(data: List<Sampah>): Int {
        if (data.isEmpty()) return 0
        val hariAda = data.map { awalHari(it.waktu) }.toSet()
        var kursor = awalHari(System.currentTimeMillis())
        if (kursor !in hariAda) kursor -= SEHARI
        var n = 0
        while (kursor in hariAda) {
            n++
            kursor -= SEHARI
        }
        return n
    }

    fun setoranHariIni(data: List<Sampah>): Int {
        val mulai = awalHari(System.currentTimeMillis())
        return data.count { it.waktu >= mulai }
    }

    fun beratHariIni(data: List<Sampah>): Double {
        val mulai = awalHari(System.currentTimeMillis())
        return data.filter { it.waktu >= mulai }.sumOf { it.berat }
    }
}
