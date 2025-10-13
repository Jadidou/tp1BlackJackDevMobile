package com.example.tp1blackjack

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import com.example.tp1blackjack.ui.theme.Tp1BlackJackTheme
import com.example.tp1blackjack.ui.theme.game.GameScreen
import com.example.tp1blackjack.ui.theme.bet.BetViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class GameScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val betViewModel = BetViewModel()

    @Test
    fun testInitialCardsDisplayed() {
        composeTestRule.setContent {
            Tp1BlackJackTheme {
                val navController = rememberNavController()
                GameScreen(navController, betViewModel)
            }
        }

        // attente pour que le jeu charge les cartes
        composeTestRule.waitForIdle()

        // vérifier qu'il y a au moins 2 cartes pour le joueur
        composeTestRule.onAllNodes(hasTestTag("PlayerCard"))
            .assertCountEquals(2)
    }

    @Test
    fun testHitIncreasesPlayerCards() {
        composeTestRule.setContent {
            Tp1BlackJackTheme {
                val navController = rememberNavController()
                GameScreen(navController, betViewModel)
            }
        }

        composeTestRule.waitForIdle()

        val initialCount = composeTestRule.onAllNodes(hasTestTag("PlayerCard")).fetchSemanticsNodes().size

        // simuler clic sur le bouton Hit
        composeTestRule.onNodeWithTag("HitButton").performClick()
        composeTestRule.waitForIdle()

        val afterHitCount = composeTestRule.onAllNodes(hasTestTag("PlayerCard")).fetchSemanticsNodes().size
        assert(afterHitCount > initialCount)
    }

    @Test
    fun testSplitShowsButtons() {
        composeTestRule.setContent {
            Tp1BlackJackTheme {
                val navController = rememberNavController()
                GameScreen(navController, betViewModel)
            }
        }

        composeTestRule.waitForIdle()

        // simuler le split
        composeTestRule.onNodeWithTag("SplitButton").performClick()
        composeTestRule.waitForIdle()

        // vérifier que les boutons pour sélectionner la main apparaissent
        composeTestRule.onNodeWithTag("SelectHand1Button").assertExists()
        composeTestRule.onNodeWithTag("SelectHand2Button").assertExists()
    }

    @Test
    fun testNextRoundResetsScreen() {
        composeTestRule.setContent {
            Tp1BlackJackTheme {
                val navController = rememberNavController()
                GameScreen(navController, betViewModel)
            }
        }

        composeTestRule.waitForIdle()

        // simuler clic sur NextRound
        composeTestRule.onNodeWithTag("NextRoundButton").performClick()
        composeTestRule.waitForIdle()

        // vérifier que les cartes du joueur sont vidées
        composeTestRule.onAllNodes(hasTestTag("PlayerCard")).assertCountEquals(0)
    }
}