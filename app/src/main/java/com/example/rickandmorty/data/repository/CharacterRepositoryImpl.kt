package com.example.rickandmorty.data.repository

import com.example.rickandmorty.data.remote.api.RickAndMortyApi
import com.example.rickandmorty.data.remote.dto.Character
import com.example.rickandmorty.data.remote.dto.CharacterResponse
import com.example.rickandmorty.domain.repository.CharacterRepository

class CharacterRepositoryImpl(
    private val api: RickAndMortyApi
) : CharacterRepository {

    override suspend fun getCharacters(page: Int, name: String?): CharacterResponse {
        return api.getCharacters(page = page, name = name)
    }

    override suspend fun getCharactersByUrl(url: String): CharacterResponse {
        return api.getCharactersByUrl(url)
    }

    override suspend fun getCharacter(id: Int): Character {
        return api.getCharacter(id)
    }
}