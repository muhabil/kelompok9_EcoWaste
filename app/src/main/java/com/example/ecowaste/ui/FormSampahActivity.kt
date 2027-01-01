package com.example.ecowaste.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.Sampah
import com.example.ecowaste.databinding.ActivityFormSampahBinding
import com.example.ecowaste.util.FormatUtil
import com.example.ecowaste.util.PoinHelper
import com.example.ecowaste.util.SessionManager
import kotlinx.coroutines.launch

/**
 * Satu form untuk dua mode:
 *  - Tambah (CREATE): dibuka tanpa EXTRA_ID
 *  - Edit   (UPDATE): dibuka dengan EXTRA_ID berisi id sampah yang diedit
 */
class FormSampahActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormSampahBinding
    private var idEdit = -1
    private var sampahLama: Sampah? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormSampahBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dao = EcoDatabase.getInstance(this).sampahDao()
        idEdit = intent.getIntExtra(EXTRA_ID, -1)

        // Dropdown jenis sampah
        binding.actJenis.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, PoinHelper.namaJenis)
        )
        binding.actJenis.setText(PoinHelper.namaJenis[0], false)

        // Estimasi poin berubah otomatis saat jenis atau berat berubah
        binding.actJenis.setOnItemClickListener { _, _, _, _ -> perbaruiEstimasi() }
        binding.etBerat.doAfterTextChanged { perbaruiEstimasi() }

        binding.btnKembali.setOnClickListener { finish() }

        if (idEdit != -1) {
            // Mode edit: isi form dengan data lama
            binding.tvJudul.text = "Edit Sampah"
            binding.btnSimpan.text = "Simpan Perubahan"
            lifecycleScope.launch {
                val data = dao.getById(idEdit)
                if (data != null) {
                    sampahLama = data
                    isiForm(data)
                }
            }
        } else {
            binding.tvTanggal.text = "Tanggal: ${FormatUtil.tanggalHariIni()}"
        }

        binding.btnSimpan.setOnClickListener { simpan() }
    }

    private fun isiForm(data: Sampah) {
        binding.actJenis.setText(data.jenis, false)
        binding.etBerat.setText(data.berat.toString())
        binding.etCatatan.setText(data.catatan)
        binding.tvTanggal.text = "Tanggal: ${data.tanggal}"
        perbaruiEstimasi()
    }

    // Membaca berat dari kolom input; koma dianggap titik
    private fun bacaBerat(): Double? =
        binding.etBerat.text.toString().replace(',', '.').toDoubleOrNull()

    private fun perbaruiEstimasi() {
        val jenis = binding.actJenis.text.toString()
        val berat = bacaBerat() ?: 0.0
        val poin = PoinHelper.hitungPoin(jenis, berat)

        binding.tvEstimasi.text = "$poin poin"
        binding.tvRumus.text =
            "Rumus: ${FormatUtil.angka(berat)} kg × ${PoinHelper.poinPerKg(jenis)} poin/kg"
    }

    private fun simpan() {
        // Saat mode edit, tunggu sampai data lama selesai dimuat
        if (idEdit != -1 && sampahLama == null) return

        val jenis = binding.actJenis.text.toString()
        val berat = bacaBerat()
        binding.tilBerat.error = null

        if (berat == null || berat <= 0.0) {
            binding.tilBerat.error = "Masukkan berat lebih dari 0"
            return
        }

        val poin = PoinHelper.hitungPoin(jenis, berat)
        val catatan = binding.etCatatan.text.toString().trim()
        val dao = EcoDatabase.getInstance(this).sampahDao()
        val userId = SessionManager(this).getUserId()
        val lama = sampahLama

        lifecycleScope.launch {
            if (lama == null) {
                // CREATE
                dao.insert(
                    Sampah(
                        userId = userId,
                        jenis = jenis,
                        berat = berat,
                        poin = poin,
                        tanggal = FormatUtil.tanggalHariIni(),
                        catatan = catatan
                    )
                )
                Toast.makeText(this@FormSampahActivity, "Data ditambahkan, +$poin poin", Toast.LENGTH_SHORT).show()
            } else {
                // UPDATE: poin ikut dihitung ulang
                dao.update(lama.copy(jenis = jenis, berat = berat, poin = poin, catatan = catatan))
                Toast.makeText(this@FormSampahActivity, "Perubahan disimpan, poin diperbarui", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}
