package com.example.tp1blackjack.ui.theme.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp1blackjack.data.api.DeckApi
import com.example.tp1blackjack.data.model.Card
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GameViewModel(private val deckApi: DeckApi) : ViewModel() {

    private val _playerCards = MutableStateFlow<List<Card>>(emptyList())
    val playerCards: StateFlow<List<Card>> = _playerCards

    private val _dealerCards = MutableStateFlow<List<Card>>(emptyList())
    val dealerCards: StateFlow<List<Card>> = _dealerCards

    private val _deckId = MutableStateFlow<String?>(null)
    val deckId: StateFlow<String?> = _deckId

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        startNewGame()
    }

    fun startNewGame() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val deckResponse = deckApi.newDeck()
                _deckId.value = deckResponse.deck_id
                drawInitialCards()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun drawInitialCards() {
        _deckId.value?.let { id ->
            val drawResponse = deckApi.drawCards(id, 4)

            val allCards = drawResponse.cards.map { apiCard ->
                Card(
                    image = apiCard.image,
                    value = apiCard.value,
                    suit = apiCard.suit,
                    code = apiCard.code
                )
            }

            _playerCards.value = listOf(allCards[0], allCards[2])
            _dealerCards.value = listOf(allCards[1], allCards[3])
        }
    }

    fun hit() {
        viewModelScope.launch {
            _deckId.value?.let { id ->
                val drawResponse = deckApi.drawCards(id, 1)

                val newCards = drawResponse.cards.map { apiCard ->
                    Card(
                        image = apiCard.image,
                        value = apiCard.value,
                        suit = apiCard.suit,
                        code = apiCard.code
                    )
                }

                _playerCards.value = _playerCards.value + newCards
            }
        }
    }

    fun stand() {
        viewModelScope.launch {
            while (calculatePoints(_dealerCards.value) < 17) {
                _deckId.value?.let { id ->
                    val drawResponse = deckApi.drawCards(id, 1)

                    val newCards = drawResponse.cards.map { apiCard ->
                        Card(
                            image = apiCard.image,
                            value = apiCard.value,
                            suit = apiCard.suit,
                            code = apiCard.code
                        )
                    }

                    _dealerCards.value = _dealerCards.value + newCards
                }
            }
        }
    }

    fun calculatePoints(cards: List<Card>): Int {
        var total = 0
        var aces = 0

        for (card in cards) {
            total += when (card.value) {
                "ACE" -> {
                    aces++
                    11
                }
                "KING", "QUEEN", "JACK" -> 10
                else -> card.value.toIntOrNull() ?: 0
            }
        }

        while (total > 21 && aces > 0) {
            total -= 10
            aces--
        }

        return total
    }
}
