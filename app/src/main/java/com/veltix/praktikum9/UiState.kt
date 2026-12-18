package com.veltix.praktikum9

sealed interface FilmUiState {

    data object Loading : FilmUiState

    data class Success(
        val films: List<Film>,
        val total: Int
    ) : FilmUiState

    data class Error(val error: ApiError) : FilmUiState
}
