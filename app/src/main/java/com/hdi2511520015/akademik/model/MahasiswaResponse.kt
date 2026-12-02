package com.hdi2511520015.akademik.model

import com.google.gson.annotations.SerializedName

// GET list / search: data = array
data class MahasiswaResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<Mahasiswa>
)

data class Mahasiswa(
    @SerializedName("id")
    val id: String,

    @SerializedName("nim")
    val nim: String,

    @SerializedName("nama")
    val nama: String,

    @SerializedName("jurusan")
    val jurusan: String? = null,

    // Dikirim server (FK) -> dipakai untuk pre-fill form Edit
    @SerializedName("jurusan_id")
    val jurusanId: String? = null
)

// GET by ID: data = object tunggal, bukan list
data class MahasiswaDetailResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: Mahasiswa? = null
)

// POST/PUT/DELETE: data nullable (berisi {"id"} atau null)
data class MahasiswaPostResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: PostId? = null
)

data class PostId(
    @SerializedName("id")
    val id: String? = null
)
