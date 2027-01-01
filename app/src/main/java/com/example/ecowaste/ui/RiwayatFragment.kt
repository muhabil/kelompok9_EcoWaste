package com.example.ecowaste.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecowaste.data.EcoDatabase
import com.example.ecowaste.databinding.FragmentRiwayatBinding
import com.example.ecowaste.util.SessionManager
import kotlinx.coroutines.launch

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: SampahAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Klik satu baris -> buka halaman detail
        adapter = SampahAdapter(emptyList()) { sampah ->
            val intent = Intent(requireContext(), DetailSampahActivity::class.java)
            intent.putExtra(FormSampahActivity.EXTRA_ID, sampah.id)
            startActivity(intent)
        }
        binding.rvSampah.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSampah.adapter = adapter

        // Tombol + untuk menambah data
        binding.fabTambah.setOnClickListener {
            startActivity(Intent(requireContext(), FormSampahActivity::class.java))
        }
    }

    // Muat ulang tiap kali halaman tampil (setelah tambah / edit / hapus)
    override fun onResume() {
        super.onResume()
        muatData()
    }

    private fun muatData() {
        val ctx = requireContext()
        val userId = SessionManager(ctx).getUserId()
        val dao = EcoDatabase.getInstance(ctx).sampahDao()

        viewLifecycleOwner.lifecycleScope.launch {
            val data = dao.getAll(userId)
            adapter.setData(data)
            binding.tvJumlah.text = "${data.size} setoran tercatat"
            binding.tvKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
