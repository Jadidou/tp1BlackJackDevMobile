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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.tp1blackjack.data.api.ApiClient
import com.example.tp1blackjack.ui.theme.bet.BetViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow


@Composable
fun GameScreen(
    navController: NavHostController,
    betViewModel: BetViewModel
) {
    // Création du ViewModel du jeu avec factory pour passer le deckApi et la mise
    val viewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(ApiClient.deckApi, betViewModel.bet)
    )

    // Collecte des StateFlow pour l'UI (auto recomposition à chaque changement)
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
    val scroll = rememberScrollState() // Scroll vertical pour tout l’écran

    // -------------------- Fond dégradé diagonal --------------------
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    ),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            )
            .graphicsLayer { rotationZ = 15f } // effet diagonale
    )

    // -------------------- Contenu principal --------------------
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Croupier ---
        Text(
            "Croupier",
            color = Color(0xFFFFD700), // or
            style = MaterialTheme.typography.titleLarge
        )

        // Affichage des cartes du croupier
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            if (dealerCards.isNotEmpty()) {
                dealerCards.forEachIndexed { index, card ->
                    if (isDealerHidden && index == 1) {
                        // Cache la deuxième carte du croupier
                        Box(
                            modifier = Modifier
                                .width(70.dp)
                                .height(100.dp)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("??", color = Color.White, style = MaterialTheme.typography.titleLarge)
                        }
                    } else {
                        CardImageOrText(card.code, card.value) // Affiche la carte normalement
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- Joueur ---
        Text("Joueur", color = Color(0xFFFFD700), style = MaterialTheme.typography.titleLarge)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Boucle sur toutes les mains du joueur
            playerHands.forEachIndexed { index, hand ->
                val isActive = index == activeIndex
                Text(
                    text = "Main ${index + 1}${if (isActive) " (active)" else ""}",
                    color = Color(0xFFFAFAFA)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (hand.isEmpty()) {
                        Text("(Aucune carte)", color = Color(0xFFB0BEC5))
                    } else {
                        hand.forEach { card -> CardImageOrText(card.code, card.value) }
                    }
                }
                // Points de la main
                val pts = viewModel.calculatePoints(hand)
                Text("Points main ${index + 1}: $pts", color = Color(0xFFB0BEC5))
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- Boutons du joueur ---
        Row {
            Button(onClick = { viewModel.hit() }, modifier = Modifier.padding(8.dp)) {
                Text("Piger", color = Color.White)
            }
            Button(onClick = { viewModel.stand() }, modifier = Modifier.padding(8.dp)) {
                Text("Arrêter", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Boutons pour le split si possible
        if (viewModel.canSplit()) {
            Row {
                Button(onClick = { viewModel.split() }, modifier = Modifier.padding(8.dp)) { Text("Split") }
                Button(onClick = { viewModel.skipSplit() }, modifier = Modifier.padding(8.dp)) { Text("Ne pas Split") }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sélection des mains après un split
        val splitDone by viewModel.splitDone.collectAsState()
        if (splitDone) {
            Row {
                Button(onClick = { viewModel.selectHand(0) }, modifier = Modifier.padding(8.dp)) { Text("Main 1") }
                Button(onClick = { viewModel.selectHand(1) }, modifier = Modifier.padding(8.dp)) { Text("Main 2") }
            }
        }

        // --- Choix de l’As ---
        val activeHand = playerHands.getOrNull(activeIndex)
        if (activeHand?.any { it.value == "ACE" } == true && playerAceChoice == null) {
            Row {
                Button(onClick = { viewModel.chooseAceValue(1) }, modifier = Modifier.padding(8.dp)) { Text("As = 1") }
                Button(onClick = { viewModel.chooseAceValue(11) }, modifier = Modifier.padding(8.dp)) { Text("As = 11") }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Résultats & jetons ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Vos points : $playerPoints", color = Color(0xFFFAFAFA))
            Text("Points croupier : $dealerPoints", color = Color(0xFFFAFAFA))
            Text("Vos jetons : $playerTokens", color = Color(0xFFB0BEC5))
            Text("Jetons croupier : $dealerTokens", color = Color(0xFFB0BEC5))
            if (showLossPopup) Text("Vous avez perdu !", color = Color(0xFFEF5350))
            if (result.isNotEmpty()) {
                Text(
                    result,
                    color = if (result.contains("gagné", true)) Color(0xFF66BB6A) else Color(0xFFEF5350)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = { viewModel.nextRound() }) { Text("Prochain tour") }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { navController.navigate("bet") }) { Text("Retour à la mise") }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Probabilités des cartes restantes ---
        val probs = viewModel.getCardProbabilities()
        Text("Probabilités (extrait) :", color = Color(0xFFFAFAFA))
        probs.forEach { (k, v) ->
            Text("$k : ${"%.2f".format(v)} %", color = Color(0xFFB0BEC5))
        }

        // Indicateur de chargement si nécessaire
        if (isLoading) {
            Spacer(modifier = Modifier.height(18.dp))
            CircularProgressIndicator(color = Color(0xFFFFD700))
        }
    }
}

// -------------------- Composable pour afficher une carte --------------------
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
            // Affiche l'image si disponible
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = value,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Sinon affiche juste le texte (valeur de la carte)
            Text(value)
        }
    }
}
