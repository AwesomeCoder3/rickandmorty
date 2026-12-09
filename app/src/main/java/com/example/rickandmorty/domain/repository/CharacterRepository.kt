package com.example.rickandmorty.domain.repository

import com.example.rickandmorty.data.remote.dto.CharacterDto
import com.example.rickandmorty.data.remote.dto.CharacterResponseDto

interface CharacterRepository {

    suspend fun getCharacters(page: Int = 1, name: String? = null): CharacterResponseDto

    suspend fun getCharactersByUrl(url: String): CharacterResponseDto

    suspend fun getCharacter(id: Int): CharacterDto
}