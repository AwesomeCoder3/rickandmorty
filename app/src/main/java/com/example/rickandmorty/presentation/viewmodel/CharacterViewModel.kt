package com.example.rickandmorty.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty.data.remote.dto.Character
import com.example.rickandmorty.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ScreenState {
    data object Loading : ScreenState
    data class Success(val characters: List<Character>, val hasMore: Boolean) : ScreenState
    data class Error(val message: String) : ScreenState
}

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val repository: CharacterRepository
) : ViewModel() {

    private val _screenState = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val screenState: StateFlow<ScreenState> = _screenState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var characters = mutableListOf<Character>()
    private var nextUrl: String? = null
    private var currentName: String? = null
    private var loadJob: Job? = null

    init {
        loadCharacters()
    }

    fun loadCharacters(name: String? = currentName) {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            try {
                val response = if (nextUrl == null) {
                    repository.getCharacters(name = name)
                } else {
                    repository.getCharactersByUrl(nextUrl!!)
                }
                characters.addAll(response.results)
                nextUrl = response.info.next
                _screenState.value = ScreenState.Success(
                    characters = characters.toList(),
                    hasMore = nextUrl != null
                )
            } catch (e: Exception) {
                if (characters.isEmpty()) {
                    _screenState.value = ScreenState.Error(e.message ?: "Unknown error")
                } else {
                    _screenState.value = ScreenState.Success(
                        characters = characters.toList(),
                        hasMore = false
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        val name = query.ifBlank { null }
        if (name == currentName) return
        currentName = name
        nextUrl = null
        characters.clear()
        _screenState.value = ScreenState.Loading
        loadJob?.cancel()
        loadCharacters(name)
    }
}