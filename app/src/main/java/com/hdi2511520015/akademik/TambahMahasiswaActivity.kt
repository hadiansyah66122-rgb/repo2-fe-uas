package com.hdi2511520015.akademik

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.hdi2511520015.akademik.api.ApiConfig
import com.hdi2511520015.akademik.databinding.ActivityTambahMahasiswaBinding
import com.hdi2511520015.akademik.util.parseErrorMessage
import com.hdi2511520015.akademik.util.setupJurusanDropdown
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class TambahMahasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahMahasiswaBinding
    private var selectedJurusanId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Tambah Mahasiswa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupJurusanDropdown(
            activity = this,
            tilJurusan = binding.tilJurusan,
            actvJurusan = binding.actvJurusan
        ) { jurusan ->
            selectedJurusanId = jurusan.id
        }

        binding.btnSimpan.setOnClickListener { simpan() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun simpan() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusanId = selectedJurusanId

        // Validasi client
        if (nama.isEmpty() || nim.isEmpty() || jurusanId.isEmpty()) {
            if (jurusanId.isEmpty()) {
                binding.tilJurusan.error = "Pilih jurusan terlebih dahulu"
            }
            Toast.makeText(this, "Lengkapi nama, NIM, dan pilih jurusan", Toast.LENGTH_SHORT).show()
            return
        }
        if (nim.length < 8) {
            binding.etNim.error = "NIM minimal 8 karakter"
            return
        }

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val body = mapOf("nama" to nama, "nim" to nim, "jurusan_id" to jurusanId)
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().addMahasiswa(body)
                }
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(this@TambahMahasiswaActivity, "Tersimpan", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish() // list di MainActivity auto-refresh lewat ActivityResultLauncher
                } else {
                    // Gagal: form TIDAK ditutup
                    val msg = response.body()?.message ?: parseErrorMessage(response)
                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Gagal (${response.code()}): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: SocketTimeoutException) {
                Toast.makeText(
                    this@TambahMahasiswaActivity, "Timeout — periksa IP & port", Toast.LENGTH_LONG
                ).show()
            } catch (e: IOException) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Gagal terhubung (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: HttpException) {
                Toast.makeText(
                    this@TambahMahasiswaActivity, "Kesalahan HTTP (${e.code()})", Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Terjadi kesalahan (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "SIMPAN"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}
