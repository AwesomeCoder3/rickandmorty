package com.example.rickandmorty.presentation.viewmodel

import com.example.rickandmorty.data.remote.dto.Character
import com.example.rickandmorty.data.remote.dto.CharacterResponse
import com.example.rickandmorty.data.remote.dto.Info
import com.example.rickandmorty.data.remote.dto.Location
import com.example.rickandmorty.domain.repository.CharacterRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: CharacterRepository

    private fun makeCharacter(id: Int, name: String) = Character(
        id = id,
        name = name,
        status = "Alive",
        species = "Human",
        type = "",
        gender = "Male",
        origin = Location("Earth", ""),
        location = Location("Earth", ""),
        image = "",
        episode = emptyList(),
        url = "",
        created = ""
    )

    private fun makeResponse(
        characters: List<Character>,
        next: String? = null,
        prev: String? = null
    ) = CharacterResponse(
        info = Info(count = characters.size, pages = 1, next = next, prev = prev),
        results = characters
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init loads first page`() = runTest {
        coEvery { repository.getCharacters(any(), any()) } returns
                makeResponse(listOf(makeCharacter(1, "Rick")))

        val viewModel = CharacterViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.screenState.value as ScreenState.Success
        assertEquals(1, state.characters.size)
        assertEquals("Rick", state.characters[0].name)
        coVerify(exactly = 1) { repository.getCharacters(any(), any()) }
    }

    @Test
    fun `loadCharacters appends next page`() = runTest {
        val page2Url = "https://rickandmortyapi.com/api/character?page=2"
        coEvery { repository.getCharacters(any(), any()) } returns
                makeResponse(listOf(makeCharacter(1, "Rick")), next = page2Url)
        coEvery { repository.getCharactersByUrl(page2Url) } returns
                makeResponse(listOf(makeCharacter(2, "Morty")))

        val viewModel = CharacterViewModel(repository)
        advanceUntilIdle()

        val firstState = viewModel.screenState.value as ScreenState.Success
        assertTrue(firstState.hasMore)

        viewModel.loadCharacters()
        advanceUntilIdle()

        val state = viewModel.screenState.value as ScreenState.Success
        assertEquals(2, state.characters.size)
        assertEquals("Rick", state.characters[0].name)
        assertEquals("Morty", state.characters[1].name)
        coVerify(exactly = 1) { repository.getCharactersByUrl(page2Url) }
    }

    @Test
    fun `search clears list and loads fresh`() = runTest {
        coEvery { repository.getCharacters(any(), isNull()) } returns
                makeResponse(listOf(makeCharacter(1, "Rick")))
        coEvery { repository.getCharacters(any(), eq("Morty")) } returns
                makeResponse(listOf(makeCharacter(2, "Morty")))

        val viewModel = CharacterViewModel(repository)
        advanceUntilIdle()

        viewModel.onSearchQueryChanged("Morty")
        advanceUntilIdle()

        val state = viewModel.screenState.value as ScreenState.Success
        assertEquals(1, state.characters.size)
        assertEquals("Morty", state.characters[0].name)
        coVerify { repository.getCharacters(any(), eq("Morty")) }
    }

    @Test
    fun `error is set on failure`() = runTest {
        coEvery { repository.getCharacters(any(), any()) } throws RuntimeException("Network error")

        val viewModel = CharacterViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.screenState.value as ScreenState.Error
        assertEquals("Network error", state.message)
    }

    @Test
    fun `hasMore is false when next is null`() = runTest {
        coEvery { repository.getCharacters(any(), any()) } returns
                makeResponse(listOf(makeCharacter(1, "Rick")), next = null)

        val viewModel = CharacterViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.screenState.value as ScreenState.Success
        assertFalse(state.hasMore)
    }
}