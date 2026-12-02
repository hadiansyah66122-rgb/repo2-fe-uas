package com.hdi2511520015.akademik.util

import org.json.JSONObject
import retrofit2.Response

// Untuk respons 400/404/409: body() = null, pesan server ada di errorBody().
// Tanpa ini Toast hanya menampilkan "Conflict"/"Not Found", bukan pesan dari server.
fun parseErrorMessage(response: Response<*>): String {
    return try {
        val raw = response.errorBody()?.string()
        if (raw.isNullOrEmpty()) return response.message()
        JSONObject(raw).optString("message", response.message())
    } catch (_: Exception) {
        response.message()
    }
}
