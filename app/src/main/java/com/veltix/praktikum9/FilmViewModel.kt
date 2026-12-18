package com.veltix.praktikum9

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FilmViewModel(
    private val repository: FilmRepository = FilmRepository()
) : ViewModel() {
    private val _state = MutableStateFlow<FilmUiState>(FilmUiState.Loading)
    val state: StateFlow<FilmUiState> =
        _state.asStateFlow()

    private var query = ""

    init {
        load()
    }

    fun load(term: String = query) {
        query = term
        _state.value = FilmUiState.Loading
        viewModelScope.launch {
            when (val result = repository.getFilms(term)) {
                is ApiResult.Success -> _state.value =
                    FilmUiState.Success(result.data.items, result.data.total)
                is ApiResult.Failure -> _state.value = FilmUiState.Error(result.error)
            }
        }
    }
}