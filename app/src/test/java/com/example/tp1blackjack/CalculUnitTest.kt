package com.example.tp1blackjack

import androidx.compose.ui.test.junit4.createComposeRule
import com.example.tp1blackjack.data.api.ApiClient.deckApi
import com.example.tp1blackjack.data.model.Card
import com.example.tp1blackjack.ui.theme.game.GameViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Test

import org.junit.Assert.*
import org.junit.Rule

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class CalculUnitTest {

    //pour le joueur
    @Test
    fun testCalculatePoints_player() {
        val viewModel = GameViewModel(deckApi, MutableStateFlow(100))
        val hand = listOf(
            Card("url", "ACE", "HEARTS", "code"),
            Card("url", "KING", "HEARTS", "code")
        )
        val points = viewModel.calculatePoints(hand)
        assertEquals(21, points)
    }

    //pour le croupier
    @Test
    fun testCalculatePoints_dealerHiddenCard() {
        val viewModel = GameViewModel(deckApi, MutableStateFlow(100))
        val dealerHand = listOf(
            Card("url", "ACE", "SPADES", "code"),
            Card("url", "6", "HEARTS", "code")
        )
        val points = viewModel.calculatePoints(dealerHand)
        assertEquals(17, points)
    }

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testPlayerCardsAfterHit() {
        val viewModel = GameViewModel(deckApi, MutableStateFlow(100))
        // lancer le jeu et tirer une carte
        runBlocking {
            viewModel.startNewGame()
            viewModel.hit()
        }
        assertTrue(viewModel.playerCards.value.size > 2) // initialement 2
    }

    @Test
    fun testMultipleAces() {
        val viewModel = GameViewModel(deckApi, MutableStateFlow(100))
        val hand = listOf(
            Card("url", "ACE", "HEARTS", "code"),
            Card("url", "ACE", "DIAMONDS", "code"),
            Card("url", "9", "CLUBS", "code")
        )
        val points = viewModel.calculatePoints(hand)
        assertEquals(21, points) // 11 + 1 + 9
    }
}