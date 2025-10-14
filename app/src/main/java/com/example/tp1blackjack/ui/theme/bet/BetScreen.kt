package com.example.tp1blackjack.ui.theme.bet


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@Composable
fun BetScreen(
    navController: NavHostController,
    viewModel: BetViewModel
) {
    val tokens by viewModel.tokens.collectAsState()
    val bet by viewModel.bet.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF001F1F),
                        Color(0xFF003333),
                        Color(0xFF00A86B)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(25.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "💎 Choisissez votre mise 💎",
                color = Color.Cyan,
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Jetons : $tokens", color = Color.White)
            Text("Mise actuelle : $bet", color = Color(0xFF00FF99))

        Slider(
            value = bet.toFloat(),
            onValueChange = { viewModel.setBet(it.toInt()) },
            valueRange = 1f..100f,
            steps = 99
        )

            Button(
                onClick = { navController.navigate("game") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Cyan,
                    contentColor = Color.Black
                )
            ) {
                Text("Commencer 🚀")
            }
        }
    }
}
