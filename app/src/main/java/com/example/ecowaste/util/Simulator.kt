package com.example.ecowaste.util

import android.content.Context
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Simulasi: seolah-olah banyak pengguna menyetor sampah.
 * Setiap setoran baru masuk ke database, sehingga dashboard admin
 * (yang memantau database lewat Flow) langsung berubah.
 */
object Simulator {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null

    var intervalMs: Long = 2000L
    val berjalan: Boolean get() = job?.isActive == true

    private val namaBaru = listOf(
        "Intan Permata", "Galih Saputra", "Laras Ayu", "Yoga Wijaya",
        "Citra Anindya", "Reza Maulana", "Putri Amelia", "Dimas Aji"
    )

    fun mulai(context: Context) {
        if (berjalan) return
        val app = context.applicationContext
        job = scope.launch {
            while (true) {
                delay(intervalMs)
                tambahSatu(app)
            }
        }
    }

    fun berhenti() {
        job?.cancel()
        job = null
    }

    /** Tambah satu setoran dari pengguna simulasi (kadang pengguna baru). */
    fun tambahSatu(context: Context) {
        val app = context.applicationContext
        scope.launch {
            val db = EcoDatabase.getInstance(app)
            val semua = db.userDao().getAll().filter { it.email.endsWith("@sim.ecowaste") }
            val pengguna: User = if (semua.isEmpty() || Random.nextInt(100) < 12) {
                val nama = namaBaru.random() + " " + Random.nextInt(10, 99)
                val email = "sim${System.currentTimeMillis()}@sim.ecowaste"
                val baru = User(nama = nama, email = email, passwordHash = SecurityUtil.hash("sim"),
                    tanggalDaftar = FormatUtil.tanggalHariIni())
                baru.copy(id = db.userDao().insert(baru).toInt())
            } else semua.random()

            val jenis = SeedData.jenisAcak(Random)
            val berat = Random.nextInt(3, 50) / 10.0
            db.sampahDao().insert(
                SeedData.buat(pengguna.id, jenis, berat, System.currentTimeMillis(), "Setoran simulasi")
            )
        }
    }
}
