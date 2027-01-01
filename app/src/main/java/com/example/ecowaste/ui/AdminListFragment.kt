package com.example.ecowaste.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.data.Sampah
import com.example.ecowaste.data.User
import com.example.ecowaste.databinding.FragmentAdminListBinding
import com.example.ecowaste.databinding.ItemPenggunaBinding
import com.example.ecowaste.util.FormatUtil
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Daftar milik admin: semua setoran (RecyclerView) atau semua pengguna (RecyclerView). */
class AdminListFragment : Fragment() {

    private var _binding: FragmentAdminListBinding? = null
    private val binding get() = _binding!!

    private val modePengguna: Boolean get() = arguments?.getBoolean(ARG_PENGGUNA, false) ?: false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = EcoDatabase.getInstance(requireContext())
        binding.rvList.layoutManager = LinearLayoutManager(requireContext())

        if (modePengguna) {
            binding.tvJudulList.text = "Daftar Pengguna"
            val adapter = PenggunaAdapter()
            binding.rvList.adapter = adapter
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    combine(db.userDao().observeAll(), db.sampahDao().observeAll()) { u, s -> Pair(u, s) }
                        .collect { (users, sampah) ->
                            adapter.setData(users, sampah)
                            binding.tvJumlahList.text = "${users.size} akun terdaftar (termasuk pengguna simulasi)"
                        }
                }
            }
        } else {
            binding.tvJudulList.text = "Semua Setoran"
            val adapter = SampahAdapter(emptyList()) { s: Sampah ->
                val intent = Intent(requireContext(), DetailSampahActivity::class.java)
                intent.putExtra(FormSampahActivity.EXTRA_ID, s.id)
                startActivity(intent)
            }
            binding.rvList.adapter = adapter
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    combine(db.sampahDao().observeAll(), db.userDao().observeAll()) { s, u -> Pair(s, u) }
                        .collect { (sampah, users) ->
                            adapter.namaUser = users.associate { it.id to it.nama }
                            adapter.setData(sampah)
                            binding.tvJumlahList.text = "${sampah.size} setoran • ketuk untuk detail, edit, atau hapus"
                        }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PENGGUNA = "pengguna"
        fun setoran() = AdminListFragment().apply { arguments = bundleOf(ARG_PENGGUNA to false) }
        fun pengguna() = AdminListFragment().apply { arguments = bundleOf(ARG_PENGGUNA to true) }
    }
}

/** Adapter RecyclerView untuk daftar pengguna. */
class PenggunaAdapter : RecyclerView.Adapter<PenggunaAdapter.VH>() {

    private var users: List<User> = emptyList()
    private var sampah: List<Sampah> = emptyList()

    class VH(val b: ItemPenggunaBinding) : RecyclerView.ViewHolder(b.root)

    fun setData(u: List<User>, s: List<Sampah>) {
        users = u
        sampah = s
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemPenggunaBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = users.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = users[position]
        val milik = sampah.filter { it.userId == u.id }
        val b = holder.b
        b.tvInisial.text = u.nama.take(1).uppercase()
        b.tvNama.text = u.nama
        b.tvEmail.text = u.email
        val jenis = when {
            u.role == User.ROLE_ADMIN -> "Admin"
            u.email.endsWith("@sim.ecowaste") -> "Pengguna simulasi"
            else -> "Akun terdaftar"
        }
        b.tvInfo.text = "$jenis • ${milik.size} setoran • ${FormatUtil.angka(milik.sumOf { it.berat })} kg"
        b.tvPoin.text = "${milik.sumOf { it.poin }} poin"
    }
}
