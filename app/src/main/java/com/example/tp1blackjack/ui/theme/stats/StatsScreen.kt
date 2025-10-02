package com.example.tp1blackjack.ui.theme.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

data class StatsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val totalFactures: Int = 0,
    val totalMontant: Double = 0.0,
    val moyenneFacture: Double = 0.0
)

@Composable
fun StatsScreen(viewModel: StatsViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    when {
        state.isLoading -> Text("Chargement...")
        state.error != null -> Text("Erreur : ${state.error}")
        else -> {
            Column {
                Text("Nombre de factures : ${state.totalFactures}")
                Text("Total : ${state.totalMontant} $")
                Text("Moyenne : ${state.moyenneFacture} $")
            }
        }
    }
}