package com.example.ecowaste.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.example.ecowaste.R
import com.example.ecowaste.databinding.ItemInfoPoinBinding
import com.example.ecowaste.databinding.LayoutInfoSdgBinding
import android.content.res.ColorStateList

/** Mengatur kartu SDGs: ketuk kartu untuk melihat peran EcoWaste pada tujuan tersebut. */
object SdgBinder {

    private val isi = mapOf(
        12 to Pair(
            "SDG 12 - Konsumsi & Produksi yang Bertanggung Jawab (tujuan utama)",
            "Target 12.5: pada 2030 mengurangi timbulan sampah secara substansial lewat pencegahan, pengurangan, daur ulang, dan penggunaan kembali. EcoWaste membantu warga memilah dan mencatat sampahnya sejak dari rumah."
        ),
        11 to Pair(
            "SDG 11 - Kota & Permukiman Berkelanjutan",
            "Pengelolaan sampah kota yang baik membuat lingkungan lebih bersih, sehat, dan layak huni. Sampah yang sudah terpilah meringankan beban TPS dan TPA."
        ),
        13 to Pair(
            "SDG 13 - Penanganan Perubahan Iklim",
            "Sampah organik yang menumpuk menghasilkan gas metana. Memilah dan mengomposkannya, serta mendaur ulang bahan anorganik, membantu menekan emisi gas rumah kaca."
        ),
        14 to Pair(
            "SDG 14 - Ekosistem Lautan",
            "Sampah plastik yang bocor ke sungai akhirnya berakhir di laut. Memilah plastik dari sumbernya mengurangi sampah laut."
        ),
        15 to Pair(
            "SDG 15 - Ekosistem Daratan",
            "Mengurangi sampah yang dibuang sembarangan dan ditimbun menjaga kualitas tanah, air tanah, dan habitat makhluk hidup."
        )
    )

    fun bind(b: LayoutInfoSdgBinding) {
        fun tampil(n: Int) {
            val data = isi[n] ?: return
            b.tvSdgJudul.text = data.first
            b.tvSdgIsi.text = data.second
        }
        tampil(12)
        b.cardSdg12.setOnClickListener { tampil(12) }
        b.cardSdg11.setOnClickListener { tampil(11) }
        b.cardSdg13.setOnClickListener { tampil(13) }
        b.cardSdg14.setOnClickListener { tampil(14) }
        b.cardSdg15.setOnClickListener { tampil(15) }
    }

    /** Mengisi legenda grafik donat: titik warna, nama, dan persentase. */
    fun isiLegenda(
        wadah: ViewGroup,
        inflater: LayoutInflater,
        nama: List<String>,
        nilai: List<Double>,
        warna: List<Int>
    ) {
        wadah.removeAllViews()
        val total = nilai.sum()
        nama.forEachIndexed { i, n ->
            val baris = ItemInfoPoinBinding.inflate(inflater, wadah, false)
            baris.viewDot.backgroundTintList = ColorStateList.valueOf(warna[i])
            baris.tvJenis.text = n
            val persen = if (total > 0) (nilai[i] / total * 100).toInt() else 0
            baris.tvPoin.text = "$persen%"
            wadah.addView(baris.root)
        }
    }

    @Suppress("unused")
    private fun warnaHijau(ctx: android.content.Context) = ContextCompat.getColor(ctx, R.color.eco_green)
}
