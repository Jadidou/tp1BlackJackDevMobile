package com.example.tp1blackjack.ui.theme.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.tp1blackjack.data.api.DeckApi
import com.example.tp1blackjack.data.api.ApiClient
import com.example.tp1blackjack.ui.theme.bet.BetViewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


@Composable
fun GameScreen(
    navController: NavHostController,
    betViewModel: BetViewModel
) {

    val deckApi = remember { ApiClient.deckApi }

    val viewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(ApiClient.deckApi, betViewModel.bet)
    )

    val playerCards by viewModel.playerCards.collectAsState()
    val dealerCards by viewModel.dealerCards.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val result by viewModel.gameResult.collectAsState()
    val playerAceChoice by viewModel.playerAceChoice.collectAsState()

    val playerPoints by viewModel.playerPoints.collectAsState()
    val dealerPoints by viewModel.dealerPoints.collectAsState()
    val playerTokens by viewModel.playerTokens.collectAsState()
    val dealerTokens by viewModel.dealerTokens.collectAsState()
    val showLossPopup by viewModel.showLossPopup.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // --- Croupier ---
            Text("Croupier", style = MaterialTheme.typography.titleLarge)
            Row {
                if (dealerCards.isNotEmpty()) {
                    if (viewModel.isDealerHidden.collectAsState().value) {
                        Image(
                            painter = rememberAsyncImagePainter(dealerCards[0].image),
                            contentDescription = dealerCards[0].value,
                            modifier = Modifier.size(80.dp)
                        )
                        if (dealerCards.size > 1) {
                            Text("??", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(8.dp))
                        }
                    } else {
                        dealerCards.forEach { card ->
                            Image(
                                painter = rememberAsyncImagePainter(card.image),
                                contentDescription = card.value,
                                modifier = Modifier.size(80.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Joueur ---
            Text("Joueur", style = MaterialTheme.typography.titleLarge)
            Row {
                playerCards.forEach { card ->
                    Image(
                        painter = rememberAsyncImagePainter(card.image),
                        contentDescription = card.value,
                        modifier = Modifier.size(80.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Boutons Joueur ---
            Row {
                Button(onClick = { viewModel.hit() }, modifier = Modifier.padding(8.dp)) {
                    Text("Piger")
                }
                Button(onClick = { viewModel.stand() }, modifier = Modifier.padding(8.dp)) {
                    Text("Arrêter")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Choix As ---
            if (playerCards.any { it.value == "ACE" } && playerAceChoice == null) {
                Row {
                    Button(onClick = { viewModel.chooseAceValue(1) }, modifier = Modifier.padding(8.dp)) {
                        Text("As = 1")
                    }
                    Button(onClick = { viewModel.chooseAceValue(11) }, modifier = Modifier.padding(8.dp)) {
                        Text("As = 11")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Résultats & Jetons ---
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Vos points : $playerPoints", style = MaterialTheme.typography.titleMedium)
                Text("Points du croupier : $dealerPoints", style = MaterialTheme.typography.titleMedium)

                Text("Vos jetons : $playerTokens", style = MaterialTheme.typography.titleMedium)
                Text("Jetons du croupier : $dealerTokens", style = MaterialTheme.typography.titleMedium)

                if (showLossPopup) {
                    Text("Vous avez perdu ! Le croupier prend vos jetons !", color = MaterialTheme.colorScheme.error)
                }

                if (result.isNotEmpty()) {
                    Text(result, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.nextRound() },
                modifier = Modifier.padding(8.dp)
            ) {
                Text("Prochain tour")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- Bouton Retour ---
            Button(onClick = { navController.navigate("bet") }) {
                Text("Retour à la mise")
            }

            Spacer(modifier = Modifier.height(16.dp))
            val cardProbabilities = remember { derivedStateOf { viewModel.getCardProbabilities() } }

            Text("Probabilités des cartes restantes :", style = MaterialTheme.typography.titleMedium)
            cardProbabilities.value.forEach { (value, prob) ->
                Text("$value : ${"%.2f".format(prob)} %")
            }

        }

        if (isLoading) {
            CircularProgressIndicator()
        }
    }
}
