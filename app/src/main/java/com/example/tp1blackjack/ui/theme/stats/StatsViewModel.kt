package com.example.tp1blackjack.ui.theme.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp1blackjack.data.repository.DeckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ViewModel pour l'écran des statistiques
class StatsViewModel(private val repo: DeckRepository) : ViewModel() {

    // 1. Crée un StateFlow privé mutable qui contient l'état complet de l'UI.
    //    On commence en mode chargement (isLoading = true)
    private val _uiState = MutableStateFlow(StatsUiState(isLoading = true))

    // 2. Expose un StateFlow public en lecture seule pour que l'UI puisse l'observer
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    // 3. Le bloc init sert à lancer le chargement initial des données
    init {
        loadStats()
    }

    // 4. Fonction qui charge les statistiques depuis le repository
    fun loadStats() {
        viewModelScope.launch {
            try {
                // Utilise le viewModelScope pour lancer une coroutine liée au cycle de vie du ViewModel
                val statsList = repo.getStats() // retourne List<CardCount>

                // --- Calculs ---
                // Total du nombre d'éléments (factures / cartes jouées, etc.)
                val totalFactures = statsList.sumOf { it.count }

                // Calcul du montant total selon la valeur des cartes
                val totalMontant = statsList.sumOf { cardCount ->
                    // Convertit la valeur de la carte en points
                    val points = when (cardCount.value) {
                        "ACE" -> 11 // As = 11 par défaut pour le calcul initial
                        "KING", "QUEEN", "JACK" -> 10// Valeurs numériques
                        else -> cardCount.value.toIntOrNull() ?: 0
                    }
                    points * cardCount.count
                }.toDouble() // Conversion en Double

                // Calcul de la moyenne
                val moyenneFacture = if (totalFactures > 0) {
                    totalMontant / totalFactures
                } else {
                    0.0
                }

                // 5. Met à jour le StateFlow avec les nouvelles données et désactive isLoading
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        totalFactures = totalFactures,
                        totalMontant = totalMontant,
                        moyenneFacture = moyenneFacture
                    )
                }

            } catch (e: Exception) {
                // 6. En cas d'erreur, met à jour l'état pour afficher le message d'erreur
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }
}
