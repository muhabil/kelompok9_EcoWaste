package com.example.ecowaste.util

import java.security.MessageDigest

object SecurityUtil {

    /** Mengubah password menjadi hash SHA-256 (heksadesimal) sebelum disimpan. */
    fun hash(teks: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(teks.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
