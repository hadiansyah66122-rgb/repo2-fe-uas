package com.hdi2511520015.akademik

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.hdi2511520015.akademik.adapter.MahasiswaAdapter
import com.hdi2511520015.akademik.api.ApiConfig
import com.hdi2511520015.akademik.databinding.ActivityMainBinding
import com.hdi2511520015.akademik.databinding.DialogDetailMahasiswaBinding
import com.hdi2511520015.akademik.model.Mahasiswa
import com.hdi2511520015.akademik.util.parseErrorMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MahasiswaAdapter

    // Setelah Tambah (POST 201) -> list auto-refresh
    private val tambahLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) loadData()
    }

    // Setelah Edit (PUT 200) -> list auto-refresh
    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) loadData()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = MahasiswaAdapter(
            onItemClick = { mahasiswa -> showDetail(mahasiswa.id) },
            onEdit = { mahasiswa -> bukaEdit(mahasiswa) },
            onHapus = { mahasiswa -> konfirmasiHapus(mahasiswa) }
        )
        binding.rvMahasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvMahasiswa.adapter = adapter
    }

    private fun setupActions() {
        binding.btnTambah.setOnClickListener {
            tambahLauncher.launch(Intent(this, TambahMahasiswaActivity::class.java))
        }

        binding.btnCari.setOnClickListener {
            val keyword = binding.etSearch.text.toString().trim()
            loadData(keyword.ifEmpty { null })
        }

        binding.btnReset.setOnClickListener {
            binding.etSearch.text?.clear()
            loadData()
        }

        binding.btnTestConnection.setOnClickListener { cekKoneksiApi() }
    }

    // ---------------------------------------------------------------
    // 3.1 Uji Koneksi API (GET mahasiswa.php)
    // ---------------------------------------------------------------
    private fun cekKoneksiApi() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnTestConnection.isEnabled = false
        updateStatus("Status: Menghubungkan ke server...", Color.DKGRAY)

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDaftarMahasiswa()
                }

                if (response.isSuccessful) {
                    val body = response.body()
                    val jumlahData = body?.data?.size ?: 0
                    updateStatus(
                        "Status: Terhubung (HTTP ${response.code()})\n" +
                                "Pesan: ${body?.message ?: "OK"} ($jumlahData data ditemukan)",
                        Color.parseColor("#2E7D32") // hijau
                    )
                } else {
                    updateStatus(
                        "Status: Gagal merespons (HTTP ${response.code()} - ${response.message()})",
                        Color.parseColor("#C62828")
                    )
                }
            } catch (e: SocketTimeoutException) {
                updateStatus(
                    "Status: Timeout — server terlalu lama merespons. Periksa IP & port server.",
                    Color.parseColor("#C62828")
                )
            } catch (e: IOException) {
                updateStatus(
                    "Status: Gagal terhubung — salah IP/port atau server mati (${e.localizedMessage})",
                    Color.parseColor("#C62828")
                )
            } catch (e: HttpException) {
                updateStatus("Status: Kesalahan HTTP (${e.code()})", Color.parseColor("#C62828"))
            } catch (e: Exception) {
                updateStatus(
                    "Status: Terjadi kesalahan (${e.localizedMessage})",
                    Color.parseColor("#C62828")
                )
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnTestConnection.isEnabled = true
            }
        }
    }

    private fun updateStatus(pesan: String, warna: Int) {
        binding.tvConnectionStatus.text = pesan
        binding.tvConnectionStatus.setTextColor(warna)
    }

    // ---------------------------------------------------------------
    // 3.2 GET list + search
    // ---------------------------------------------------------------
    private fun loadData(keyword: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword.isNullOrEmpty()) {
                        ApiConfig.getApiService().getDaftarMahasiswa()
                    } else {
                        ApiConfig.getApiService().searchMahasiswa(keyword)
                    }
                }

                if (response.isSuccessful) {
                    val list = response.body()?.data.orEmpty()
                    adapter.updateData(list)
                    binding.tvHeader.text = "Data Mahasiswa (${list.size})"
                    if (list.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text =
                            if (keyword.isNullOrEmpty()) "Belum ada data"
                            else "Tidak ditemukan untuk \"$keyword\""
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                    }
                } else {
                    val pesan = "Gagal memuat (${response.code()}): ${parseErrorMessage(response)}"
                    Toast.makeText(this@MainActivity, pesan, Toast.LENGTH_LONG).show()
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = pesan
                }
            } catch (e: SocketTimeoutException) {
                tampilkanKosong("Timeout — periksa IP & port server.")
            } catch (e: IOException) {
                tampilkanKosong("Gagal terhubung (${e.localizedMessage})")
            } catch (e: HttpException) {
                tampilkanKosong("Kesalahan HTTP (${e.code()})")
            } catch (e: Exception) {
                tampilkanKosong("Terjadi kesalahan (${e.localizedMessage})")
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun tampilkanKosong(pesan: String) {
        binding.tvEmpty.visibility = View.VISIBLE
        binding.tvEmpty.text = pesan
    }

    // ---------------------------------------------------------------
    // 3.2 GET by ID -> modal card pop-up detail
    // ---------------------------------------------------------------
    private fun showDetail(id: String) {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDetailMahasiswa(id)
                }
                if (response.isSuccessful) {
                    val m = response.body()?.data
                    if (m != null) {
                        tampilkanModalDetail(m)
                    } else {
                        Toast.makeText(
                            this@MainActivity, "Data tidak ditemukan", Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Detail gagal (${response.code()}): ${parseErrorMessage(response)}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal memuat detail (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun tampilkanModalDetail(m: Mahasiswa) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val dialogBinding = DialogDetailMahasiswaBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        dialogBinding.tvDetailInisial.text =
            m.nama.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        dialogBinding.tvDetailNama.text = m.nama
        dialogBinding.tvDetailId.text = "#${m.id}"
        dialogBinding.tvDetailNim.text = m.nim
        dialogBinding.tvDetailJurusan.text = m.jurusan ?: "-"
        dialogBinding.tvDetailJurusanId.text = m.jurusanId ?: "-"

        dialogBinding.btnDetailEdit.setOnClickListener {
            dialog.dismiss()
            bukaEdit(m)
        }
        dialogBinding.btnDetailTutup.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    // ---------------------------------------------------------------
    // 3.4 Edit (PUT) -> buka form Edit
    // ---------------------------------------------------------------
    private fun bukaEdit(m: Mahasiswa) {
        val intent = Intent(this, EditMahasiswaActivity::class.java).apply {
            putExtra(EditMahasiswaActivity.EXTRA_ID, m.id)
            putExtra(EditMahasiswaActivity.EXTRA_NAMA, m.nama)
            putExtra(EditMahasiswaActivity.EXTRA_NIM, m.nim)
            putExtra(EditMahasiswaActivity.EXTRA_JURUSAN, m.jurusan)
            putExtra(EditMahasiswaActivity.EXTRA_JURUSAN_ID, m.jurusanId)
        }
        editLauncher.launch(intent)
    }

    // ---------------------------------------------------------------
    // 3.4 Hapus (DELETE) dengan dialog konfirmasi
    // ---------------------------------------------------------------
    private fun konfirmasiHapus(m: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle("Hapus?")
            .setMessage("Yakin hapus ${m.nama} (${m.nim})? Tidak bisa dibatalkan.")
            .setPositiveButton("Hapus") { _, _ -> hapus(m.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapus(id: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().deleteMahasiswa(id)
                }
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(this@MainActivity, "Dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    val msg = response.body()?.message ?: parseErrorMessage(response)
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal (${response.code()}): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: SocketTimeoutException) {
                Toast.makeText(
                    this@MainActivity, "Timeout — periksa IP & port", Toast.LENGTH_LONG
                ).show()
            } catch (e: IOException) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal terhubung (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Terjadi kesalahan (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
