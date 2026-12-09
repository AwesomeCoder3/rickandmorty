package com.example.rickandmorty.data.remote.api

import com.example.rickandmorty.data.remote.dto.Character
import com.example.rickandmorty.data.remote.dto.CharacterResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface RickAndMortyApi {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int = 1,
        @Query("name") name: String? = null
    ): CharacterResponse

    @GET
    suspend fun getCharactersByUrl(@Url url: String): CharacterResponse

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): Character

    companion object {
        const val BASE_URL = "https://rickandmortyapi.com/api/"
    }
}