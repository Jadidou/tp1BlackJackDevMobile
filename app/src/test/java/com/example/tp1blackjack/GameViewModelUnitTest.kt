package com.example.tp1blackjack

import com.example.tp1blackjack.data.api.ApiClient.deckApi
import com.example.tp1blackjack.data.model.Card
import com.example.tp1blackjack.ui.theme.game.GameViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*

class GameViewModelUnitTest {

    private val betFlow = MutableStateFlow(100)

    @Test
    fun testCalculatePoints_player_blackjack() {
        val viewModel = GameViewModel(deckApi, betFlow)
        val hand = listOf(
            Card("url", "ACE", "HEARTS", "code"),
            Card("url", "KING", "HEARTS", "code")
        )
        val points = viewModel.calculatePoints(hand)
        assertEquals(21, points)
    }

    @Test
    fun testCalculatePoints_dealer_withHiddenCard() {
        val viewModel = GameViewModel(deckApi, betFlow)
        val dealerHand = listOf(
            Card("url", "ACE", "SPADES", "code"),
            Card("url", "6", "HEARTS", "code")
        )
        val points = viewModel.calculatePoints(dealerHand)
        assertEquals(17, points)
    }

    @Test
    fun testCalculatePoints_multipleAces() {
        val viewModel = GameViewModel(deckApi, betFlow)
        val hand = listOf(
            Card("url", "ACE", "HEARTS", "code"),
            Card("url", "ACE", "DIAMONDS", "code"),
            Card("url", "9", "CLUBS", "code")
        )
        val points = viewModel.calculatePoints(hand)
        assertEquals(21, points) // 11 + 1 + 9
    }

    @Test
    fun testCalculatePoints_bust() {
        val viewModel = GameViewModel(deckApi, betFlow)
        val hand = listOf(
            Card("url", "10", "HEARTS", "code"),
            Card("url", "KING", "CLUBS", "code"),
            Card("url", "5", "DIAMONDS", "code")
        )
        val points = viewModel.calculatePoints(hand)
        assertEquals(25, points) // dépassement
    }
}
