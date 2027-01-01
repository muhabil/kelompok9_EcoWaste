package com.example.ecowaste.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabel "user": menyimpan akun pengguna.
 * Email dibuat unik agar satu email tidak bisa mendaftar dua kali.
 * Kolom role membedakan "USER" (warga) dan "ADMIN" (pengelola).
 */
@Entity(
    tableName = "user",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val email: String,
    val passwordHash: String,   // password disimpan dalam bentuk hash, bukan teks asli
    val tanggalDaftar: String,
    val role: String = ROLE_USER
) {
    companion object {
        const val ROLE_USER = "USER"
        const val ROLE_ADMIN = "ADMIN"
    }
}
