package com.example.ecowaste.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    // Mengembalikan id baris baru; gagal bila email sudah terdaftar
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): User?

    @Query("SELECT * FROM user WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): User?

    // Ubah nama akun (fitur rename)
    @Query("UPDATE user SET nama = :nama WHERE id = :id")
    suspend fun updateNama(id: Int, nama: String)

    // Semua akun, dipantau terus (Flow) agar tampilan admin ikut berubah
    @Query("SELECT * FROM user ORDER BY id ASC")
    fun observeAll(): Flow<List<User>>

    @Query("SELECT * FROM user ORDER BY id ASC")
    suspend fun getAll(): List<User>

    @Query("SELECT COUNT(*) FROM user")
    suspend fun getJumlah(): Int

    // Hapus akun simulasi saja (email berakhiran @sim.ecowaste)
    @Query("DELETE FROM user WHERE email LIKE '%@sim.ecowaste'")
    suspend fun deleteSimulasi()
}
