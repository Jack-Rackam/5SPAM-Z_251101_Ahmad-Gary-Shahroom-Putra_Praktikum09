package com.veltix.praktikum9

// Hasil pemanggilan API: berhasil membawa data, gagal membawa ApiError.
sealed interface ApiResult<out T> {

    data class Success<T>(val data: T) : ApiResult<T>

    data class Failure(val error: ApiError) : ApiResult<Nothing>
}