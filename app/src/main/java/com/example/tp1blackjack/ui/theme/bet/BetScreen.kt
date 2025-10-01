package com.example.tp1blackjack.ui.theme.bet


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@Composable
fun BetScreen(
    navController: NavHostController,
    viewModel: BetViewModel = viewModel()
) {
    val tokens by viewModel.tokens.collectAsState()
    val bet by viewModel.bet.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Jetons : $tokens",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Votre mise : $bet",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Slider(
            value = bet.toFloat(),
            onValueChange = { viewModel.setBet(it.toInt()) },
            valueRange = 1f..100f,
            steps = 99
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            navController.navigate("game")
        }) {
            Text("Lancer la partie")
        }
    }
}