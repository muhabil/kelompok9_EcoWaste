package com.example.ecowaste.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtil {

    private val localeId: Locale = Locale.forLanguageTag("id-ID")

    /** Tanggal hari ini, contoh: 06 Des 2026 */
    fun tanggalHariIni(): String = tanggal(System.currentTimeMillis())

    /** Tanggal dari waktu (milidetik), contoh: 06 Des 2026 */
    fun tanggal(waktu: Long): String =
        SimpleDateFormat("dd MMM yyyy", localeId).format(Date(waktu))

    /** Jam, contoh: 14:05:09 */
    fun jam(waktu: Long): String =
        SimpleDateFormat("HH:mm:ss", localeId).format(Date(waktu))

    /** Angka dengan koma desimal gaya Indonesia, contoh: 2.5 menjadi "2,5" */
    fun angka(nilai: Double): String =
        DecimalFormat("#,##0.##", DecimalFormatSymbols(localeId)).format(nilai)
}
