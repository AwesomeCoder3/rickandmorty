package com.example.rickandmorty.domain.repository

import com.example.rickandmorty.data.remote.dto.Character
import com.example.rickandmorty.data.remote.dto.CharacterResponse

interface CharacterRepository {

    suspend fun getCharacters(page: Int = 1, name: String? = null): CharacterResponse

    suspend fun getCharactersByUrl(url: String): CharacterResponse

    suspend fun getCharacter(id: Int): Character
}