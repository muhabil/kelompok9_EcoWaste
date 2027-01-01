package com.example.ecowaste.util

import android.content.Context
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.Sampah
import com.example.ecowaste.data.User
import kotlin.random.Random

/**
 * Data awal aplikasi: HANYA akun admin dan akun demo.
 * Tidak ada data setoran contoh, sehingga dashboard admin mulai dari 0
 * dan bertambah langsung saat pengguna menginput sampah.
 */
object SeedData {

    // Akun admin tunggal (diingat oleh pembuat aplikasi)
    const val ADMIN_EMAIL = "admin@ecowaste.com"
    const val ADMIN_PASSWORD = "EcoAdmin@9"

    const val DEMO_EMAIL = "user@ecowaste.com"

    suspend fun pastikan(context: Context) {
        val userDao = EcoDatabase.getInstance(context).userDao()
        val tgl = FormatUtil.tanggalHariIni()

        if (userDao.getByEmail(ADMIN_EMAIL) == null) {
            userDao.insert(User(nama = "Admin EcoWaste", email = ADMIN_EMAIL,
                passwordHash = SecurityUtil.hash(ADMIN_PASSWORD), tanggalDaftar = tgl, role = User.ROLE_ADMIN))
        }
        if (userDao.getByEmail(DEMO_EMAIL) == null) {
            userDao.insert(User(nama = "Pengguna Demo", email = DEMO_EMAIL,
                passwordHash = SecurityUtil.hash("user123"), tanggalDaftar = tgl))
        }
    }

    fun jenisAcak(rnd: Random): String {
        val r = rnd.nextInt(100)
        return when {
            r < 30 -> "Plastik"
            r < 52 -> "Organik"
            r < 70 -> "Kertas"
            r < 82 -> "Logam"
            r < 92 -> "Kaca"
            else -> "Elektronik"
        }
    }

    fun buat(userId: Int, jenis: String, berat: Double, waktu: Long, catatan: String) = Sampah(
        userId = userId, jenis = jenis, berat = berat,
        poin = PoinHelper.hitungPoin(jenis, berat),
        tanggal = FormatUtil.tanggal(waktu), catatan = catatan, waktu = waktu
    )

    /** Kembalikan semua angka ke 0: hapus seluruh setoran dan pengguna simulasi. */
    suspend fun reset(context: Context) {
        val db = EcoDatabase.getInstance(context)
        db.sampahDao().deleteSemua()
        db.userDao().deleteSimulasi()
    }
}
