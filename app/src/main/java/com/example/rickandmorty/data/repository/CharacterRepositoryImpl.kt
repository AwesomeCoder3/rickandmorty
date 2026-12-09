package com.example.rickandmorty.data.repository

import com.example.rickandmorty.data.remote.api.RickAndMortyApi
import com.example.rickandmorty.data.remote.dto.CharacterDto
import com.example.rickandmorty.data.remote.dto.CharacterResponseDto
import com.example.rickandmorty.domain.repository.CharacterRepository

class CharacterRepositoryImpl(
    private val api: RickAndMortyApi
) : CharacterRepository {

    override suspend fun getCharacters(page: Int, name: String?): CharacterResponseDto {
        return api.getCharacters(page = page, name = name)
    }

    override suspend fun getCharactersByUrl(url: String): CharacterResponseDto {
        return api.getCharactersByUrl(url)
    }

    override suspend fun getCharacter(id: Int): CharacterDto {
        return api.getCharacter(id)
    }
}