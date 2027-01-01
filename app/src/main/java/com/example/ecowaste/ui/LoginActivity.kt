package com.example.ecowaste.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.databinding.ActivityLoginBinding
import com.example.ecowaste.util.SecurityUtil
import com.example.ecowaste.util.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = EcoDatabase.getInstance(this)
        val session = SessionManager(this)

        binding.btnMasuk.setOnClickListener {
            val email = binding.etEmail.text.toString().trim().lowercase()
            val password = binding.etPassword.text.toString()

            binding.tilEmail.error = null
            binding.tilPassword.error = null

            // Validasi input
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Format email tidak valid"
                return@setOnClickListener
            }
            if (password.length < 6) {
                binding.tilPassword.error = "Password minimal 6 karakter"
                return@setOnClickListener
            }

            // Cocokkan dengan data di database
            lifecycleScope.launch {
                val user = db.userDao().getByEmail(email)
                if (user == null || user.passwordHash != SecurityUtil.hash(password)) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Email atau password salah",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    // Simpan sesi, lalu masuk ke halaman utama
                    session.simpanLogin(user.id, user.nama, user.role)
                    val intent = Intent(this@LoginActivity, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
            }
        }

        // Kotak akun demo: mengisi email & password otomatis (admin login manual)
        binding.boxDemoUser.setOnClickListener {
            binding.etEmail.setText("user@ecowaste.com")
            binding.etPassword.setText("user123")
        }
        binding.tvDaftar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
