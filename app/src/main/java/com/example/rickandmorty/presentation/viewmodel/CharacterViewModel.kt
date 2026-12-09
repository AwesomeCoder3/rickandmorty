package com.example.rickandmorty.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty.data.remote.dto.CharacterDto
import com.example.rickandmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharacterViewModel(
    private val repository: CharacterRepository
) : ViewModel() {

    private val _characters = MutableStateFlow<List<CharacterDto>>(emptyList())
    val characters: StateFlow<List<CharacterDto>> = _characters.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var nextUrl: String? = null
    private var currentName: String? = null

    init {
        loadCharacters()
    }

    fun loadCharacters(name: String? = currentName) {
        if (_isLoading.value) return
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val response = if (nextUrl == null) {
                    repository.getCharacters(name = name)
                } else {
                    repository.getCharactersByUrl(nextUrl!!)
                }
                _characters.value += response.results
                nextUrl = response.info.next
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun search(name: String?) {
        currentName = name
        nextUrl = null
        _characters.value = emptyList()
        loadCharacters(name)
    }

    fun hasMore(): Boolean = nextUrl != null

    class Factory(
        private val repository: CharacterRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CharacterViewModel(repository) as T
        }
    }
}