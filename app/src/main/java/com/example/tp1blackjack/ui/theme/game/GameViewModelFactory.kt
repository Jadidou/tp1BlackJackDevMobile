package com.example.tp1blackjack.ui.theme.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tp1blackjack.data.api.DeckApi
import kotlinx.coroutines.flow.StateFlow

class GameViewModelFactory(private val deckApi: DeckApi, private val bet: StateFlow<Int>) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(deckApi, bet) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}