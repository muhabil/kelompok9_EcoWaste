package com.example.ecowaste.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SampahDao {

    // ---------- CRUD ----------
    @Insert
    suspend fun insert(sampah: Sampah): Long

    @Insert
    suspend fun insertAll(daftar: List<Sampah>)

    @Update
    suspend fun update(sampah: Sampah)

    @Delete
    suspend fun delete(sampah: Sampah)

    // Riwayat milik satu user, data terbaru di atas
    @Query("SELECT * FROM sampah WHERE userId = :userId ORDER BY id DESC")
    suspend fun getAll(userId: Int): List<Sampah>

    @Query("SELECT * FROM sampah WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): Sampah?

    // ---------- Query hitung total (satu user) ----------
    // SUM bernilai null jika belum ada data, maka tipenya dibuat nullable
    @Query("SELECT SUM(berat) FROM sampah WHERE userId = :userId")
    suspend fun getTotalBerat(userId: Int): Double?

    @Query("SELECT SUM(poin) FROM sampah WHERE userId = :userId")
    suspend fun getTotalPoin(userId: Int): Int?

    @Query("SELECT COUNT(*) FROM sampah WHERE userId = :userId")
    suspend fun getJumlahSetoran(userId: Int): Int

    // ---------- Query untuk grafik user ----------
    @Query("SELECT * FROM sampah WHERE userId = :userId ORDER BY waktu DESC")
    fun observeByUser(userId: Int): Flow<List<Sampah>>

    // ---------- Query untuk admin (seluruh pengguna) ----------
    // Flow = data dipantau terus; saat ada setoran baru, admin langsung diperbarui
    @Query("SELECT * FROM sampah ORDER BY waktu DESC")
    fun observeAll(): Flow<List<Sampah>>

    @Query("SELECT jenis, SUM(berat) AS total FROM sampah GROUP BY jenis")
    fun observeTotalPerJenis(): Flow<List<TotalJenis>>

    @Query("SELECT SUM(berat) FROM sampah")
    fun observeTotalBeratSemua(): Flow<Double?>

    @Query("SELECT SUM(poin) FROM sampah")
    fun observeTotalPoinSemua(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM sampah")
    suspend fun getJumlahSemua(): Int

    @Query("DELETE FROM sampah")
    suspend fun deleteSemua()
}
