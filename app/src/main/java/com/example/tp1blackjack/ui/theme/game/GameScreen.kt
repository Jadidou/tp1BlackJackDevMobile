package com.example.tp1blackjack.ui.theme.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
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

@Composable
fun GameScreen(
    navController: NavHostController
) {

    val deckApi = remember { ApiClient.deckApi }


    val viewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(deckApi)
    )

    val playerCards by viewModel.playerCards.collectAsState()
    val dealerCards by viewModel.dealerCards.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Text("Croupier", style = MaterialTheme.typography.titleLarge)
            Row {
                dealerCards.forEach { card ->
                    Image(
                        painter = rememberAsyncImagePainter(card.image),
                        contentDescription = card.value,
                        modifier = Modifier.size(80.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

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

            Row {
                Button(onClick = { viewModel.hit() }, modifier = Modifier.padding(8.dp)) {
                    Text("Piger")
                }
                Button(onClick = { viewModel.stand() }, modifier = Modifier.padding(8.dp)) {
                    Text("Arrêter")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = { navController.navigate("bet") }) {
                Text("Retour à la mise")
            }
        }
    }
}
