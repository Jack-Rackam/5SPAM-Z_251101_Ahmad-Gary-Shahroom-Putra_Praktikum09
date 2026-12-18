package com.veltix.praktikum9

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.HttpException
import java.io.IOException

// Isi array data pada jawaban 422.
data class ValidationItem(val path: String, val message: String)

// Setiap kegagalan diterjemahkan menjadi satu tipe dengan pesan siap tampil.
sealed class ApiError(val message: String) {

    class Unauthorized : ApiError("Sesi berakhir. Silakan masuk lagi.")

    class NotFound : ApiError("Data tidak ditemukan.")

    class Conflict : ApiError("Email anggota sudah dipakai member lain.")

    class Validation(detail: String) : ApiError("Data tidak lolos validasi: $detail")

    class Message(detail: String) : ApiError(detail)

    class TooManyRequests(retryAfter: Int?) : ApiError(
        if (retryAfter != null) {
            "Terlalu banyak permintaan. Coba lagi dalam $retryAfter detik."
        } else {
            "Terlalu banyak permintaan. Coba lagi beberapa saat lagi."
        }
    )

    class Server(val code: Int) : ApiError("Server menjawab kode $code. Coba lagi nanti.")

    data object Network : ApiError("Tidak dapat terhubung ke server.")
}

fun Throwable.toApiError(): ApiError = when (this) {
    is HttpException -> when (code()) {
        401 -> ApiError.Unauthorized()
        404 -> ApiError.NotFound()
        409 -> ApiError.Conflict()
        422 -> ApiError.Validation(validationMessage())
        429 -> ApiError.TooManyRequests(retryAfterSeconds())
        else -> ApiError.Server(code())
    }
    is IOException -> ApiError.Network
    else -> ApiError.Server(0)
}

// Header Retry-After berisi jumlah detik, bukan tanggal.
private fun HttpException.retryAfterSeconds(): Int? =
    response()?.headers()?.get("Retry-After")?.toIntOrNull()

// Respons 422 membawa data berisi array objek {path, message}, bukan objek film.
private fun HttpException.validationMessage(): String {
    val raw = response()?.errorBody()?.string().orEmpty()
    return try {
        val type = object : TypeToken<ApiResponse<List<ValidationItem>>>() {}.type
        val body: ApiResponse<List<ValidationItem>> = Gson().fromJson(raw, type)
        body.data?.firstOrNull()?.message ?: "periksa kembali isian"
    } catch (e: Exception) {
        "periksa kembali isian"
    }
}