package com.example.ecowaste.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ecowaste.databinding.FragmentEdukasiBinding
import com.example.ecowaste.databinding.ItemEdukasiBinding
import com.example.ecowaste.databinding.ItemInfoPoinBinding
import com.example.ecowaste.util.EdukasiData
import com.example.ecowaste.util.PoinHelper

/** Halaman edukasi: info poin dan cara memilah tiap jenis sampah. */
class EdukasiFragment : Fragment() {

    private var _binding: FragmentEdukasiBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEdukasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Baris info poin per jenis sampah
        for (jenis in PoinHelper.daftarJenis) {
            val baris = ItemInfoPoinBinding.inflate(layoutInflater, binding.containerPoin, false)
            baris.viewDot.backgroundTintList = ColorStateList.valueOf(PoinHelper.warna(jenis.nama))
            baris.tvJenis.text = jenis.nama
            baris.tvPoin.text = "${jenis.poinPerKg} poin / kg"
            binding.containerPoin.addView(baris.root)
        }

        // Kartu edukasi cara memilah
        for (materi in EdukasiData.daftar) {
            val kartu = ItemEdukasiBinding.inflate(layoutInflater, binding.containerEdukasi, false)
            kartu.viewDot.backgroundTintList = ColorStateList.valueOf(PoinHelper.warna(materi.jenis))
            kartu.tvJudul.text = materi.jenis
            kartu.tvDeskripsi.text = materi.deskripsi
            kartu.tvCara.text = materi.caraPilah
            kartu.tvContoh.text = "Contoh: ${materi.contoh}"
            binding.containerEdukasi.addView(kartu.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
