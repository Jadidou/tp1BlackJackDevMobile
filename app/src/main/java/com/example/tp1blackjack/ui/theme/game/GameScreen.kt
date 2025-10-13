package com.example.tp1blackjack.ui.theme.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.tp1blackjack.data.api.ApiClient
import com.example.tp1blackjack.ui.theme.bet.BetViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun GameScreen(
    navController: NavHostController,
    betViewModel: BetViewModel
) {
    val viewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(ApiClient.deckApi, betViewModel.bet)
    )

    val dealerCards by viewModel.dealerCards.collectAsState()
    val playerHands by viewModel.playerHands.collectAsState()
    val activeIndex by viewModel.activeHandIndex.collectAsState()
    val isDealerHidden by viewModel.isDealerHidden.collectAsState()
    val playerAceChoice by viewModel.playerAceChoice.collectAsState()
    val result by viewModel.gameResult.collectAsState()
    val playerPoints by viewModel.playerPoints.collectAsState()
    val dealerPoints by viewModel.dealerPoints.collectAsState()
    val playerTokens by viewModel.playerTokens.collectAsState()
    val dealerTokens by viewModel.dealerTokens.collectAsState()
    val showLossPopup by viewModel.showLossPopup.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Dealer ---
        Text("Croupier", style = MaterialTheme.typography.titleLarge)
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (dealerCards.isNotEmpty()) {
                val hidden = viewModel.isDealerHidden.collectAsState().value
                dealerCards.forEachIndexed { index, card ->
                    if (hidden && index == 1) {
                        // deuxième carte cachée
                        Box(
                            modifier = Modifier
                                .width(70.dp)
                                .height(100.dp)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("??", style = MaterialTheme.typography.titleLarge)
                        }
                    } else {
                        CardImageOrText(card.code, card.value) // card.code = URL de l'image
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(24.dp))

        // --- Player Hands ---
        Text("Joueur", style = MaterialTheme.typography.titleLarge)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            playerHands.forEachIndexed { index, hand ->
                val isActive = index == activeIndex
                Text(
                    text = "Main ${index + 1}${if (isActive) " (active)" else ""}"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (hand.isEmpty()) {
                        Text("(Aucune carte)")
                    } else {
                        hand.forEach { card ->
                            CardImageOrText(card.code, card.value) // <- utilise card.code pour l'URL
                        }
                    }
                }
                val pts = viewModel.calculatePoints(hand)
                Text("Points main ${index + 1}: $pts", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- Player Buttons ---
        Row {
            Button(onClick = { viewModel.hit() }, modifier = Modifier.padding(8.dp)) { Text("Piger") }
            Button(onClick = { viewModel.stand() }, modifier = Modifier.padding(8.dp)) { Text("Arrêter") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (viewModel.canSplit()) {
            Row {
                Button(onClick = { viewModel.split() }, modifier = Modifier.padding(8.dp)) { Text("Split") }
                Button(onClick = { viewModel.skipSplit() }, modifier = Modifier.padding(8.dp)) { Text("Ne pas Split") }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ---pour splited hands---

        val splitDone by viewModel.splitDone.collectAsState()

        if (splitDone) {
            Row {
                Button(onClick = { viewModel.selectHand(0) }, modifier = Modifier.padding(8.dp)) {
                    Text("Main 1")
                }
                Button(onClick = { viewModel.selectHand(1) }, modifier = Modifier.padding(8.dp)) {
                    Text("Main 2")
                }
            }
        }
        // --- Ace Choice ---
        val activeHand = playerHands.getOrNull(activeIndex)
        if (activeHand?.any { it.value == "ACE" } == true && playerAceChoice == null) {
            Row {
                Button(onClick = { viewModel.chooseAceValue(1) }, modifier = Modifier.padding(8.dp)) { Text("As = 1") }
                Button(onClick = { viewModel.chooseAceValue(11) }, modifier = Modifier.padding(8.dp)) { Text("As = 11") }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Results & Tokens ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Vos points : $playerPoints")
            Text("Points croupier : $dealerPoints")
            Text("Vos jetons : $playerTokens")
            Text("Jetons croupier : $dealerTokens")
            if (showLossPopup) Text("Vous avez perdu !", color = MaterialTheme.colorScheme.error)
            if (result.isNotEmpty()) Text(result, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = { viewModel.nextRound() }) { Text("Prochain tour") }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { navController.navigate("bet") }) { Text("Retour à la mise") }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Probabilities display (optional) ---
        val probs = viewModel.getCardProbabilities()
        Text("Probabilités (extrait) :")
        probs.forEach { (k, v) -> Text("$k : ${"%.2f".format(v)} %") }

        if (isLoading) {
            Spacer(modifier = Modifier.height(18.dp))
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun CardImageOrText(imageUrl: String?, value: String) {
    Box(
        modifier = Modifier
            .width(70.dp)
            .height(100.dp)
            .padding(4.dp)
            .background(Color.LightGray),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = value,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(value)
        }
    }
}
