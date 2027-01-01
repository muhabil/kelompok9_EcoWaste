package com.example.ecowaste.util

data class Edukasi(
    val jenis: String,
    val deskripsi: String,
    val caraPilah: String,
    val contoh: String
)

/** Materi edukasi pemilahan sampah (dipakai halaman Edukasi dan Detail Sampah). */
object EdukasiData {

    val daftar = listOf(
        Edukasi(
            "Plastik",
            "Plastik sulit terurai dan bisa bertahan ratusan tahun di alam.",
            "Bilas sisa makanan atau minuman, lepas tutup dan label, lalu pipihkan agar hemat tempat.",
            "Botol air mineral, gelas plastik, kantong belanja"
        ),
        Edukasi(
            "Kertas",
            "Kertas yang bersih dan kering dapat didaur ulang menjadi kertas baru.",
            "Pisahkan dari kertas basah atau berminyak, lipat atau ikat, lalu simpan di tempat kering.",
            "Koran, kardus, buku bekas"
        ),
        Edukasi(
            "Logam",
            "Kaleng dan logam dapat didaur ulang berkali-kali tanpa banyak menurunkan kualitasnya.",
            "Kosongkan dan bilas kaleng, lalu pipihkan. Hati-hati dengan tepi yang tajam.",
            "Kaleng minuman, kaleng susu, kawat bekas"
        ),
        Edukasi(
            "Kaca",
            "Kaca dapat didaur ulang tanpa batas, tetapi pecahannya berbahaya bagi petugas.",
            "Bilas dan lepas tutupnya. Bungkus pecahan dengan kertas tebal sebelum disetor.",
            "Botol sirup, toples, botol saus"
        ),
        Edukasi(
            "Organik",
            "Sampah organik dapat dijadikan kompos untuk menyuburkan tanaman.",
            "Pisahkan sisa makanan dan daun dari sampah lain, tiriskan, lalu olah menjadi kompos.",
            "Sisa sayur, kulit buah, daun kering"
        ),
        Edukasi(
            "Elektronik",
            "Sampah elektronik mengandung bahan berbahaya jika dibuang sembarangan.",
            "Jangan dibongkar sendiri. Simpan terpisah dan serahkan ke tempat pengumpulan sampah elektronik.",
            "Baterai bekas, charger rusak, ponsel lama"
        )
    )

    fun cari(jenis: String): Edukasi? = daftar.firstOrNull { it.jenis == jenis }
}
