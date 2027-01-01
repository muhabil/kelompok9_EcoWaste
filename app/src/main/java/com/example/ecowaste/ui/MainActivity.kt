package com.example.ecowaste.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.ecowaste.data.EcoDatabase
import kotlinx.coroutines.launch
import com.example.ecowaste.R
import com.example.ecowaste.databinding.ActivityMainBinding
import com.example.ecowaste.util.SessionManager
import com.example.ecowaste.util.Simulator
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Halaman utama setelah login. Berisi Navigation Drawer dan "wadah" fragment.
 * Menu drawer mengikuti peran: user (Beranda, Riwayat, Statistik, ...) atau
 * admin (Dashboard, Semua Setoran, Pengguna, ...).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)

        // Penjaga: jika belum login, kembali ke halaman login
        if (!session.sudahLogin()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        // Tombol hamburger di toolbar
        val toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.buka_menu, R.string.tutup_menu
        )
        toggle.drawerArrowDrawable.color = getColor(R.color.white)
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Menu drawer berbeda untuk admin dan user
        binding.navView.inflateMenu(
            if (session.isAdmin()) R.menu.menu_drawer_admin else R.menu.menu_drawer_user
        )
        segarkanHeader()

        binding.navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_tambah -> startActivity(Intent(this, FormSampahActivity::class.java))
                R.id.nav_logout -> konfirmasiLogout()
                else -> tampilkan(item.itemId)
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        // Tombol back menutup drawer lebih dulu
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    finish()
                }
            }
        })

        if (savedInstanceState == null) {
            tampilkan(if (session.isAdmin()) R.id.nav_admin_dashboard else R.id.nav_beranda)
        }
    }

    /** Dipanggil fragment (misalnya menu cepat di Beranda) untuk pindah halaman. */
    fun tampilkan(idMenu: Int) {
        val (fragment, judul) = pilihFragment(idMenu)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
        supportActionBar?.title = judul
        binding.navView.setCheckedItem(idMenu)
    }

    private fun pilihFragment(idMenu: Int): Pair<Fragment, String> = when (idMenu) {
        R.id.nav_riwayat -> Pair(RiwayatFragment(), "Riwayat Sampah")
        R.id.nav_statistik -> Pair(StatistikFragment(), "Statistik Saya")
        R.id.nav_edukasi -> Pair(EdukasiFragment(), "Edukasi & Info Poin")
        R.id.nav_profil -> Pair(ProfilFragment(), "Profil")
        R.id.nav_admin_dashboard -> Pair(AdminDashboardFragment(), "Dashboard Admin")
        R.id.nav_admin_setoran -> Pair(AdminListFragment.setoran(), "Semua Setoran")
        R.id.nav_admin_pengguna -> Pair(AdminListFragment.pengguna(), "Pengguna")
        R.id.nav_sdgs -> Pair(InfoSdgFragment(), "SDGs & Pengolahan")
        else -> Pair(HomeFragment(), "EcoWaste")
    }

    /** Isi ulang nama/email/peran di header drawer (dipanggil juga setelah rename). */
    fun segarkanHeader() {
        val header = binding.navView.getHeaderView(0)
        header.findViewById<TextView>(R.id.tvNavNama).text = session.getNama()
        header.findViewById<TextView>(R.id.tvNavRole).text =
            if (session.isAdmin()) "👑 Admin" else "🌱 User"
        val userId = session.getUserId()
        val dao = EcoDatabase.getInstance(this).userDao()
        lifecycleScope.launch {
            val user = dao.getById(userId)
            header.findViewById<TextView>(R.id.tvNavEmail).text = user?.email ?: ""
        }
    }

    private fun konfirmasiLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Keluar dari EcoWaste?")
            .setMessage("Kamu perlu masuk lagi untuk melihat data sampahmu.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ -> logout() }
            .show()
    }

    /** Logout: hapus sesi, hentikan simulasi, kembali ke Login (back stack dibersihkan). */
    fun logout() {
        Simulator.berhenti()
        session.logout()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
