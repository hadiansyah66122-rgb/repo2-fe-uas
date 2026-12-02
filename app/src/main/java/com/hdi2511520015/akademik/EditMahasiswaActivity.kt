package com.hdi2511520015.akademik

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.hdi2511520015.akademik.api.ApiConfig
import com.hdi2511520015.akademik.databinding.ActivityEditMahasiswaBinding
import com.hdi2511520015.akademik.util.parseErrorMessage
import com.hdi2511520015.akademik.util.setupJurusanDropdown
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class EditMahasiswaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "EXTRA_ID"
        const val EXTRA_NAMA = "EXTRA_NAMA"
        const val EXTRA_NIM = "EXTRA_NIM"
        const val EXTRA_JURUSAN = "EXTRA_JURUSAN"
        const val EXTRA_JURUSAN_ID = "EXTRA_JURUSAN_ID"
    }

    private lateinit var binding: ActivityEditMahasiswaBinding
    private var mahasiswaId: String = ""
    private var selectedJurusanId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Edit Mahasiswa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        mahasiswaId = intent.getStringExtra(EXTRA_ID).orEmpty()
        selectedJurusanId = intent.getStringExtra(EXTRA_JURUSAN_ID).orEmpty()
        val initialJurusanNama = intent.getStringExtra(EXTRA_JURUSAN).orEmpty()

        binding.tvIdInfo.text = "ID: $mahasiswaId"
        binding.etNama.setText(intent.getStringExtra(EXTRA_NAMA).orEmpty())
        binding.etNim.setText(intent.getStringExtra(EXTRA_NIM).orEmpty())

        if (mahasiswaId.isEmpty()) {
            Toast.makeText(this, "ID tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // jurusan_id ikut dikirim server pada GET -> pre-fill dropdown (bisa diubah dari daftar)
        setupJurusanDropdown(
            activity = this,
            tilJurusan = binding.tilJurusan,
            actvJurusan = binding.actvJurusan,
            initialJurusanId = selectedJurusanId,
            initialJurusanNama = initialJurusanNama,
            defaultHelperText = "Terisi otomatis; pilih bila ingin pindah jurusan"
        ) { jurusan ->
            selectedJurusanId = jurusan.id
        }

        binding.btnSimpan.setOnClickListener { update() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun update() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusanId = selectedJurusanId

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
        binding.btnSimpan.text = "Mengupdate..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val body = mapOf("nama" to nama, "nim" to nim, "jurusan_id" to jurusanId)
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().updateMahasiswa(mahasiswaId, body)
                }
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(this@EditMahasiswaActivity, "Diupdate", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish() // MainActivity -> loadData()
                } else {
                    val msg = response.body()?.message ?: parseErrorMessage(response)
                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Gagal (${response.code()}): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: SocketTimeoutException) {
                Toast.makeText(
                    this@EditMahasiswaActivity, "Timeout — periksa IP & port", Toast.LENGTH_LONG
                ).show()
            } catch (e: IOException) {
                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Gagal terhubung (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: HttpException) {
                Toast.makeText(
                    this@EditMahasiswaActivity, "Kesalahan HTTP (${e.code()})", Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Terjadi kesalahan (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "UPDATE"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}
