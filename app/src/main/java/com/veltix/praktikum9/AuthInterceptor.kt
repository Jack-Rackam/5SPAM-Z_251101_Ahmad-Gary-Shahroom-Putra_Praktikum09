package com.veltix.praktikum9

import okhttp3.Interceptor
import okhttp3.Response

// Menambahkan Authorization: Bearer <token> pada setiap permintaan.
class AuthInterceptor(private val session: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = session.token()
        if (token.isNullOrBlank()) {
            return chain.proceed(request)
        }
        val authorized = request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authorized)
    }
}