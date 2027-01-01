package com.example.ecowaste.ui

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.User
import com.example.ecowaste.databinding.ActivityRegisterBinding
import com.example.ecowaste.util.FormatUtil
import com.example.ecowaste.util.SecurityUtil
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = EcoDatabase.getInstance(this)

        binding.btnDaftar.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val email = binding.etEmail.text.toString().trim().lowercase()
            val password = binding.etPassword.text.toString()
            val konfirmasi = binding.etKonfirmasi.text.toString()

            binding.tilNama.error = null
            binding.tilEmail.error = null
            binding.tilPassword.error = null
            binding.tilKonfirmasi.error = null

            // Validasi input
            if (nama.length < 3) {
                binding.tilNama.error = "Nama minimal 3 karakter"
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Format email tidak valid"
                return@setOnClickListener
            }
            if (password.length < 6) {
                binding.tilPassword.error = "Password minimal 6 karakter"
                return@setOnClickListener
            }
            if (konfirmasi != password) {
                binding.tilKonfirmasi.error = "Konfirmasi password tidak sama"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                // Pastikan email belum dipakai
                if (db.userDao().getByEmail(email) != null) {
                    binding.tilEmail.error = "Email sudah terdaftar"
                    return@launch
                }

                db.userDao().insert(
                    User(
                        nama = nama,
                        email = email,
                        passwordHash = SecurityUtil.hash(password),
                        tanggalDaftar = FormatUtil.tanggalHariIni()
                    )
                )
                Toast.makeText(
                    this@RegisterActivity,
                    "Pendaftaran berhasil, silakan masuk",
                    Toast.LENGTH_SHORT
                ).show()
                finish()   // kembali ke halaman login
            }
        }

        binding.tvMasuk.setOnClickListener {
            finish()
        }
    }
}
