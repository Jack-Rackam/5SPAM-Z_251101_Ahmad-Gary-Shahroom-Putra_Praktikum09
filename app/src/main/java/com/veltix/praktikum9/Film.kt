package com.veltix.praktikum9

import com.google.gson.annotations.SerializedName

// Amplop seragam: { "success", "message", "data" }. T = isi "data".
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)

data class FilmListData(
    val items: List<Film>,
    val total: Int,
    val limit: Int,
    val offset: Int
)

data class Kategori(
    val id: Int,
    val name: String
)

// Satu kelas untuk list dan detail. Field yang hanya ada di detail bertipe nullable.
data class Film(
    val id: Int,
    val title: String,
    val year: Int?,
    val rating: Double,
    @SerializedName("poster_url") val posterUrl: String?,
    val categories: List<Kategori>,
    val tagline: String?,
    val overview: String?,
    val runtime: Int?
)