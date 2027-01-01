package com.example.ecowaste.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabel "sampah": setiap baris adalah satu setoran sampah milik seorang user.
 * Jika user dihapus, semua sampahnya ikut terhapus (CASCADE).
 */
@Entity(
    tableName = "sampah",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class Sampah(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val jenis: String,          // Plastik, Kertas, Logam, Kaca, Organik, Elektronik
    val berat: Double,          // dalam kilogram
    val poin: Int,              // hasil hitung otomatis: berat x poin per kg
    val tanggal: String,        // teks tanggal untuk ditampilkan
    val catatan: String = "",
    val waktu: Long = System.currentTimeMillis()   // dipakai untuk grafik per hari
)

/** Hasil query GROUP BY: total berat per jenis sampah. */
data class TotalJenis(val jenis: String, val total: Double)
