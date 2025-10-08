package com.example.tp1blackjack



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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Tp1BlackJackTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val betViewModel: BetViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        startDestination = "bet"
                    ) {
                        composable("bet") {
                            BetScreen(navController, betViewModel)
                        }
                        composable("game") {
                            GameScreen(navController,betViewModel)
                        }
                        composable("stats") {
                            StatsScreen()
                        }
                    }
                }
            }
        }
    }
}