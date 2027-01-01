package com.example.ecowaste.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.Sampah
import com.example.ecowaste.databinding.ActivityDetailSampahBinding
import com.example.ecowaste.util.EdukasiData
import com.example.ecowaste.util.FormatUtil
import com.example.ecowaste.util.PoinHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/** Halaman detail satu data sampah, lengkap dengan tombol Edit dan Hapus. */
class DetailSampahActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailSampahBinding
    private var idSampah = -1
    private var sampah: Sampah? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailSampahBinding.inflate(layoutInflater)
        setContentView(binding.root)

        idSampah = intent.getIntExtra(FormSampahActivity.EXTRA_ID, -1)

        binding.btnKembali.setOnClickListener { finish() }

        // Edit: buka form dalam mode edit
        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, FormSampahActivity::class.java)
            intent.putExtra(FormSampahActivity.EXTRA_ID, idSampah)
            startActivity(intent)
        }

        // Hapus: tanya dulu sebelum benar-benar dihapus
        binding.btnHapus.setOnClickListener { konfirmasiHapus() }
    }

    // Dimuat ulang saat kembali dari form edit
    override fun onResume() {
        super.onResume()
        muatData()
    }

    private fun muatData() {
        val dao = EcoDatabase.getInstance(this).sampahDao()
        lifecycleScope.launch {
            val data = dao.getById(idSampah)
            if (data == null) {
                finish()
                return@launch
            }
            sampah = data
            tampilkan(data)
        }
    }

    private fun tampilkan(s: Sampah) {
        binding.tvInisial.text = s.jenis.take(1).uppercase()
        binding.tvInisial.backgroundTintList = ColorStateList.valueOf(PoinHelper.warna(s.jenis))
        binding.tvJenis.text = s.jenis
        binding.tvPoin.text = "+${s.poin} poin"
        binding.tvBerat.text = "${FormatUtil.angka(s.berat)} kg"
        binding.tvTanggal.text = s.tanggal
        binding.tvRumus.text =
            "${FormatUtil.angka(s.berat)} kg × ${PoinHelper.poinPerKg(s.jenis)} poin/kg = ${s.poin} poin"
        binding.tvCatatan.text = if (s.catatan.isBlank()) "-" else s.catatan
        binding.tvTips.text = EdukasiData.cari(s.jenis)?.caraPilah ?: "-"
    }

    private fun konfirmasiHapus() {
        val data = sampah ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus data ini?")
            .setMessage(
                "Data ${data.jenis} ${FormatUtil.angka(data.berat)} kg dan ${data.poin} poinnya akan dihapus."
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                val dao = EcoDatabase.getInstance(this).sampahDao()
                lifecycleScope.launch {
                    dao.delete(data)
                    Toast.makeText(this@DetailSampahActivity, "Data dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .show()
    }
}
