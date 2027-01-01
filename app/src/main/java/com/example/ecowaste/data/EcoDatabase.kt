package com.example.ecowaste.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Database utama aplikasi (Room / SQLite).
 * Dibuat sebagai singleton agar hanya ada satu koneksi database.
 */
@Database(entities = [User::class, Sampah::class], version = 3, exportSchema = false)
abstract class EcoDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun sampahDao(): SampahDao

    companion object {
        @Volatile
        private var INSTANCE: EcoDatabase? = null

        fun getInstance(context: Context): EcoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EcoDatabase::class.java,
                    "ecowaste.db"
                )
                    .fallbackToDestructiveMigration()   // versi lama -> baru: tabel dibuat ulang
                    .build().also { INSTANCE = it }
            }
        }
    }
}
