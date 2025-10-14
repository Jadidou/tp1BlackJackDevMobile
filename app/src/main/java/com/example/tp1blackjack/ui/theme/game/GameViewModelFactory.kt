package com.example.tp1blackjack.ui.theme.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tp1blackjack.data.api.DeckApi
import kotlinx.coroutines.flow.StateFlow

// --- Factory pour créer un GameViewModel avec des paramètres personnalisés ---
class GameViewModelFactory(private val deckApi: DeckApi, // API pour gérer le deck de cartes
                           private val bet: StateFlow<Int> // Mise actuelle du joueur, passée depuis BetViewModel
) : ViewModelProvider.Factory {

    // Cette méthode est appelée quand on veut obtenir un ViewModel via la factory
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Vérifie que la classe demandée est bien GameViewModel
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") // Supprime l'avertissement de cast
            return GameViewModel(deckApi, bet) as T // Crée le ViewModel avec les paramètres
        }
        // Si une autre classe est demandée, on lance une exception
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}