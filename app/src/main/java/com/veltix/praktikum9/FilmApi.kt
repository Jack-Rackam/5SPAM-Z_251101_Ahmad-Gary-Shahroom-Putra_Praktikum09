package com.veltix.praktikum9

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FilmApi {

    @GET("films")
    suspend fun getFilms(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
        @Query("q") query: String? = null
    ): ApiResponse<FilmListData>

    @GET("films/{id}")
    suspend fun getFilm(@Path("id") id: Int): ApiResponse<Film>

    // Endpoint terlindungi: 401 bila token member sudah tidak berlaku.
    @GET("auth/member/me")
    suspend fun me(): ApiResponse<Member>

    @POST("auth/member/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<LoginData>

    @POST("auth/member/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    @POST("auth/member/logout")
    suspend fun logout(): Response<Unit>
}