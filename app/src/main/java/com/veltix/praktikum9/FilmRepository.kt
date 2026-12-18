package com.veltix.praktikum9

import retrofit2.HttpException
import java.io.IOException

class FilmRepository(private val api: FilmApi = ApiClient.filmApi) {

    suspend fun getFilms(
        query: String,
        limit: Int = 20,
        offset: Int = 0
    ): ApiResult<FilmListData> = call {
        // /films publik: token yang dicabut tetap dijawab 200. Periksa sesi lebih dulu.
        api.me()
        api.getFilms(limit, offset, query.takeIf { it.isNotBlank() })
    }

    suspend fun getFilm(id: Int): ApiResult<Film> = call { api.getFilm(id) }

    // Satu tempat pemetaan: HttpException menjadi ApiError, IOException menjadi Network.
    private suspend fun <T> call(block: suspend () -> ApiResponse<T>): ApiResult<T> =
        try {
            val response = block()
            val payload = response.data
            if (response.success && payload != null) {
                ApiResult.Success(payload)
            } else {
                ApiResult.Failure(ApiError.Message(response.message))
            }
        } catch (e: HttpException) {
            ApiResult.Failure(e.toApiError())
        } catch (e: IOException) {
            ApiResult.Failure(ApiError.Network)
        }
}
