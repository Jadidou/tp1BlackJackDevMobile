package com.example.tp1blackjack



import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tp1blackjack.ui.theme.bet.BetScreen
import com.example.tp1blackjack.ui.theme.game.GameScreen
import com.example.tp1blackjack.ui.theme.stats.StatsScreen
import com.example.tp1blackjack.ui.theme.Tp1BlackJackTheme
import com.example.tp1blackjack.ui.theme.bet.BetViewModel

// MainActivity est l'activité principale de l'application
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- Orientation de l'écran selon le type d'appareil ---
        // Si c'est une tablette (is_tablet = true), on force le mode paysage
        // Sinon, pour un téléphone, on force le mode portrait
        requestedOrientation = if (resources.getBoolean(R.bool.is_tablet)) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        // --- Contenu de l'UI avec Jetpack Compose ---
        setContent {
            Tp1BlackJackTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    // Contrôleur de navigation pour gérer les écrans
                    val navController = rememberNavController()
                    // ViewModel pour gérer les mises
                    val betViewModel: BetViewModel = viewModel()

                    // Définition du NavHost : contient les différents écrans de l'application
                    NavHost(
                        navController = navController,
                        startDestination = "bet" // écran de départ
                    ) {
                        // --- Écran de mise ---
                        composable("bet") {
                            BetScreen(navController, betViewModel)
                        }
                        // --- Écran du jeu ---
                        composable("game") {
                            GameScreen(navController,betViewModel)
                        }
                        // --- Écran des statistiques ---
                        composable("stats") {
                            StatsScreen()
                        }
                    }
                }
            }
        }
    }
}