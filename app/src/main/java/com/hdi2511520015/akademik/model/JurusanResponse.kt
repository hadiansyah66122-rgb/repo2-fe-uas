package com.hdi2511520015.akademik.model

import com.google.gson.annotations.SerializedName

data class JurusanResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: List<Jurusan> = emptyList()
)

data class Jurusan(
    @SerializedName("id")
    val id: String,

    @SerializedName("kode_jurusan")
    val kodeJurusan: String? = null,

    @SerializedName(value = "nama", alternate = ["nama_jurusan", "jurusan"])
    val nama: String,

    @SerializedName("fakultas")
    val fakultas: String? = null
) {
    override fun toString(): String =
        if (!kodeJurusan.isNullOrBlank()) "$nama ($kodeJurusan)" else nama
}
