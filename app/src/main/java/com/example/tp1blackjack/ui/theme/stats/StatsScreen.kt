package com.example.tp1blackjack.ui.theme.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue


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