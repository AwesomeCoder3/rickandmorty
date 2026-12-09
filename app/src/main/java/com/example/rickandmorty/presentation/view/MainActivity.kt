package com.example.rickandmorty.presentation.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rickandmorty.data.remote.api.RetrofitInstance
import com.example.rickandmorty.data.repository.CharacterRepositoryImpl
import com.example.rickandmorty.presentation.viewmodel.CharacterViewModel
import com.example.rickandmorty.ui.theme.RickAndMortyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickAndMortyTheme {
                val repository = CharacterRepositoryImpl(RetrofitInstance.api)
                val viewModel: CharacterViewModel = viewModel(
                    factory = CharacterViewModel.Factory(repository)
                )
                CharacterScreen(viewModel)
            }
        }
    }
}