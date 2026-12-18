package com.veltix.praktikum9

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "https://api.risethub.web.id/v1/"
    private lateinit var session: SessionManager

    // Dipanggil di onCreate() sebelum permintaan pertama.
    fun init(context: Context) {
        session = SessionManager(context.applicationContext)
    }

    private val logging = HttpLoggingInterceptor { message ->
        Log.i("OkHttp", message)
    }.apply {
        // BASIC tidak mencetak header maupun body, jadi token tidak masuk Logcat.
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .addInterceptor(logging)
            .build()
    }

    val filmApi: FilmApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FilmApi::class.java)
    }
}
