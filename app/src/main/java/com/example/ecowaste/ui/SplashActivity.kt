package com.example.ecowaste.ui

import android.content.Intent
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ecowaste.databinding.ActivitySplashBinding
import com.example.ecowaste.util.SeedData
import com.example.ecowaste.util.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Splash: logo membesar (scale) sambil muncul (alpha), lalu aplikasi
 * menyiapkan data awal dan memilih tujuan berdasarkan status login & peran.
 */
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animasi logo: scale + alpha
        binding.ivLogo.scaleX = 0.6f
        binding.ivLogo.scaleY = 0.6f
        binding.ivLogo.alpha = 0f
        binding.ivLogo.animate()
            .scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(900)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
        binding.tvTagline.alpha = 0f
        binding.tvTagline.animate().alpha(1f).setDuration(1200).start()

        val session = SessionManager(this)

        lifecycleScope.launch {
            SeedData.pastikan(this@SplashActivity)   // akun admin/demo + data contoh
            delay(1800)
            val tujuan = if (session.sudahLogin()) {
                MainActivity::class.java
            } else {
                LoginActivity::class.java
            }
            startActivity(Intent(this@SplashActivity, tujuan))
            finish()
        }
    }
}
