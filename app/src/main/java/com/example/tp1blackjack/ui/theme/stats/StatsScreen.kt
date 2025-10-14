package com.example.tp1blackjack.ui.theme.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

// --- Data class qui contient l'état de l'écran Stats ---
data class StatsUiState(
    val isLoading: Boolean = true, // Indique si les données sont en cours de chargement
    val error: String? = null, // Contient un message d'erreur si le chargement échoue
    val totalFactures: Int = 0, // Nombre total de factures/cartes
    val totalMontant: Double = 0.0, // Somme totale des montants/points
    val moyenneFacture: Double = 0.0 // Moyenne par facture/carte
)

// --- Composable pour afficher l'écran des statistiques ---
@Composable
fun StatsScreen(viewModel: StatsViewModel = viewModel()) {
    // Récupère l'état du ViewModel en temps réel via collectAsState
    val state by viewModel.uiState.collectAsState()

    when {
        state.isLoading -> Text("Chargement...") // Affiche un message de chargement si les données ne sont pas encore disponibles
        state.error != null -> Text("Erreur : ${state.error}")
        else -> {
            // Sinon, affiche les statistiques dans une colonne verticale
            Column {
                Text("Nombre de factures : ${state.totalFactures}") // Total des factures
                Text("Total : ${state.totalMontant} $") // Montant total
                Text("Moyenne : ${state.moyenneFacture} $") // Moyenne
            }
        }
    }
}