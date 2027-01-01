package com.example.ecowaste.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ecowaste.data.Sampah
import com.example.ecowaste.databinding.ItemSampahBinding
import com.example.ecowaste.util.FormatUtil
import com.example.ecowaste.util.PoinHelper

/** Adapter RecyclerView untuk daftar riwayat sampah. */
class SampahAdapter(
    private var daftar: List<Sampah>,
    private val onItemClick: (Sampah) -> Unit
) : RecyclerView.Adapter<SampahAdapter.SampahViewHolder>() {

    /** Dipakai halaman admin: peta id user -> nama, agar nama penyetor ikut tampil. */
    var namaUser: Map<Int, String> = emptyMap()

    class SampahViewHolder(val binding: ItemSampahBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SampahViewHolder {
        val binding = ItemSampahBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SampahViewHolder(binding)
    }

    override fun getItemCount(): Int = daftar.size

    override fun onBindViewHolder(holder: SampahViewHolder, position: Int) {
        val sampah = daftar[position]
        val b = holder.binding

        b.tvInisial.text = sampah.jenis.take(1).uppercase()
        b.tvInisial.backgroundTintList = ColorStateList.valueOf(PoinHelper.warna(sampah.jenis))
        val penyetor = namaUser[sampah.userId]
        b.tvJenis.text = if (penyetor == null) sampah.jenis else "${sampah.jenis} • $penyetor"
        b.tvInfo.text = "${FormatUtil.angka(sampah.berat)} kg · ${sampah.tanggal}"
        b.tvPoin.text = "+${sampah.poin} poin"

        holder.itemView.setOnClickListener { onItemClick(sampah) }
    }

    /** Mengganti isi daftar dengan data terbaru dari database. */
    fun setData(dataBaru: List<Sampah>) {
        daftar = dataBaru
        notifyDataSetChanged()
    }
}
