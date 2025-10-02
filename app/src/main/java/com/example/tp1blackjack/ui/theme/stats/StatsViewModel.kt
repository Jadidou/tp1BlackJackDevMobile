package com.example.tp1blackjack.ui.theme.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp1blackjack.data.repository.DeckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StatsViewModel(private val repo: DeckRepository) : ViewModel() {

    // 1. Create a private, mutable state flow that holds the entire UI state.
    //    It starts in a loading state.
    private val _uiState = MutableStateFlow(StatsUiState(isLoading = true))

    // 2. Expose a public, read-only StateFlow for the UI to observe.
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    // 3. The init block is a great place to trigger the initial data load.
    init {
        loadStats()
    }

    // 4. The `loadStats` function will now fetch data and build the `StatsUiState`.
    fun loadStats() {
        viewModelScope.launch {
            try {
                // Fetch the raw stats list from the repository
                val statsList = repo.getStats() // This returns List<CardCount>

                // --- Perform calculations ---
                val totalFactures = statsList.sumOf { it.count }
                val totalMontant = statsList.sumOf { cardCount ->
                    // Convert card value ("KING", "ACE", "8") to points
                    val points = when (cardCount.value) {
                        "ACE" -> 11 // Or 1, but 11 is common for initial calculation
                        "KING", "QUEEN", "JACK" -> 10
                        else -> cardCount.value.toIntOrNull() ?: 0
                    }
                    points * cardCount.count
                }.toDouble() // Convert the final sum to Double

                val moyenneFacture = if (totalFactures > 0) {
                    totalMontant / totalFactures
                } else {
                    0.0
                }

                // 5. Update the UI state with the new data and set isLoading to false.
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        totalFactures = totalFactures,
                        totalMontant = totalMontant,
                        moyenneFacture = moyenneFacture
                    )
                }

            } catch (e: Exception) {
                // 6. If an error occurs, update the state to show the error.
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }
}
