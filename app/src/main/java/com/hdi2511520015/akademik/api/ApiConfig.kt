package com.hdi2511520015.akademik.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {
    // Emulator : http://10.0.2.2[:port]/be/api/
    // HP fisik : http://[IP_LAN_Laptop][:port]/be/api/  (satu WiFi, buka firewall port 80/8080)
    // Port default (80) cukup ditulis tanpa port. Wajib diakhiri tanda "/".
    private const val BASE_URL = "http://10.0.2.2/be/api/"

    private val service: ApiInterface by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiInterface::class.java)
    }

    fun getApiService(): ApiInterface = service
}
