package com.example.ecowaste.util

import android.content.Context

/**
 * Menyimpan sesi login di SharedPreferences.
 * Selama sesi tersimpan, pengguna tidak perlu login ulang saat membuka aplikasi.
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(NAMA_PREFS, Context.MODE_PRIVATE)

    fun simpanLogin(userId: Int, nama: String, role: String) {
        prefs.edit()
            .putBoolean(KEY_LOGIN, true)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_NAMA, nama)
            .putString(KEY_ROLE, role)
            .apply()
    }

    fun sudahLogin(): Boolean = prefs.getBoolean(KEY_LOGIN, false)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getNama(): String = prefs.getString(KEY_NAMA, "") ?: ""

    fun getRole(): String = prefs.getString(KEY_ROLE, "USER") ?: "USER"

    fun isAdmin(): Boolean = getRole() == "ADMIN"

    // Dipakai setelah akun di-rename
    fun updateNama(nama: String) {
        prefs.edit().putString(KEY_NAMA, nama).apply()
    }

    // Logout: hapus seluruh data sesi
    fun logout() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val NAMA_PREFS = "ecowaste_session"
        private const val KEY_LOGIN = "sudah_login"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAMA = "nama"
        private const val KEY_ROLE = "role"
    }
}
