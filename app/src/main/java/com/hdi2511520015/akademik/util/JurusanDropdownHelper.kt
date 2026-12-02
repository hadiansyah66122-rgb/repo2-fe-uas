package com.hdi2511520015.akademik.util

import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import com.hdi2511520015.akademik.api.ApiConfig
import com.hdi2511520015.akademik.model.Jurusan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Mengelola dropdown pilihan jurusan yang diambil dari endpoint GET jurusan.php.
 */
fun setupJurusanDropdown(
    activity: AppCompatActivity,
    tilJurusan: TextInputLayout,
    actvJurusan: MaterialAutoCompleteTextView,
    initialJurusanId: String? = null,
    initialJurusanNama: String? = null,
    defaultHelperText: String = "Pilih jurusan dari daftar",
    onJurusanSelected: (Jurusan) -> Unit
) {
    var jurusanList: List<Jurusan> = emptyList()
    var isLoading = false

    if (!initialJurusanNama.isNullOrBlank()) {
        actvJurusan.setText(initialJurusanNama, false)
    }

    fun loadJurusan() {
        if (isLoading) return
        isLoading = true
        tilJurusan.helperText = "Memuat daftar jurusan..."

        activity.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDaftarJurusan()
                }
                if (response.isSuccessful && response.body()?.status == true) {
                    jurusanList = response.body()?.data.orEmpty()
                    val adapter = ArrayAdapter(
                        activity,
                        android.R.layout.simple_dropdown_item_1line,
                        jurusanList
                    )
                    actvJurusan.setAdapter(adapter)

                    if (jurusanList.isEmpty()) {
                        tilJurusan.helperText = "Daftar jurusan kosong di database"
                    } else {
                        tilJurusan.helperText = defaultHelperText
                        if (!initialJurusanId.isNullOrBlank()) {
                            jurusanList.find { it.id == initialJurusanId }?.let { matched ->
                                actvJurusan.setText(matched.toString(), false)
                            }
                        }
                    }
                } else {
                    val msg = response.body()?.message ?: parseErrorMessage(response)
                    tilJurusan.helperText = "Gagal memuat jurusan (${response.code()}) — ketuk untuk coba lagi"
                    Toast.makeText(
                        activity,
                        "Gagal memuat jurusan (${response.code()}): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                tilJurusan.helperText = "Gagal terhubung ke server — ketuk untuk coba lagi"
                Toast.makeText(
                    activity,
                    "Gagal memuat jurusan (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isLoading = false
            }
        }
    }

    actvJurusan.setOnItemClickListener { parent, _, position, _ ->
        val selected = parent.getItemAtPosition(position) as? Jurusan ?: return@setOnItemClickListener
        tilJurusan.error = null
        onJurusanSelected(selected)
    }

    actvJurusan.setOnClickListener {
        if (jurusanList.isEmpty() && !isLoading) {
            loadJurusan()
        }
    }

    loadJurusan()
}
