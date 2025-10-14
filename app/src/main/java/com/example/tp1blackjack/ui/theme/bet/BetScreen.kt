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

// -------------------- Écran de mise --------------------
@Composable
fun BetScreen(
    navController: NavHostController, // pour naviguer vers GameScreen
    viewModel: BetViewModel // ViewModel contenant jetons et mise
) {
    // Récupération des valeurs réactives depuis le ViewModel
    val tokens by viewModel.tokens.collectAsState()
    val bet by viewModel.bet.collectAsState()

    // Box avec fond radial dégradé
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
            // Titre principal
            Text(
                text = "💎 Choisissez votre mise 💎",
                color = Color.Cyan,
                style = MaterialTheme.typography.headlineSmall
            )

            // Affichage des jetons et de la mise actuelle
            Text("Jetons : $tokens", color = Color.White)
            Text("Mise actuelle : $bet", color = Color(0xFF00FF99))

            // Slider pour ajuster la mise
            Slider(
                value = bet.toFloat(),
                onValueChange = { viewModel.setBet(it.toInt()) },
                valueRange = 1f..100f, // plage de 1 à 100
                steps = 99
            )

            // Bouton pour commencer la partie
            Button(
                onClick = { navController.navigate("game") }, // navigation vers GameScreen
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
