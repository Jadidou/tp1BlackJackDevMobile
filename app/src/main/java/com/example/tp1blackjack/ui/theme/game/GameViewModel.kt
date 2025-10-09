package com.example.tp1blackjack.ui.theme.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp1blackjack.data.api.DeckApi
import com.example.tp1blackjack.data.model.Card
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GameViewModel(private val deckApi: DeckApi, private val bet: StateFlow<Int>) : ViewModel() {

    private val _playerCards = MutableStateFlow<List<Card>>(emptyList())
    val playerCards: StateFlow<List<Card>> = _playerCards

    private val _dealerCards = MutableStateFlow<List<Card>>(emptyList())
    val dealerCards: StateFlow<List<Card>> = _dealerCards

    private val _deckId = MutableStateFlow<String?>(null)
    val deckId: StateFlow<String?> = _deckId

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _gameResult = MutableStateFlow<String>("")
    val gameResult: StateFlow<String> = _gameResult

    private val _playerAceChoice = MutableStateFlow<Int?>(null)
    val playerAceChoice: StateFlow<Int?> = _playerAceChoice

    private val _isDealerHidden = MutableStateFlow(true)
    val isDealerHidden: StateFlow<Boolean> = _isDealerHidden

    private val _playerPoints = MutableStateFlow(0)
    val playerPoints: StateFlow<Int> = _playerPoints

    private val _dealerPoints = MutableStateFlow(0)
    val dealerPoints: StateFlow<Int> = _dealerPoints

    private val _playerTokens = MutableStateFlow(1000) // Jetons initiaux
    val playerTokens: StateFlow<Int> = _playerTokens

    private val _dealerTokens = MutableStateFlow(1000)
    val dealerTokens: StateFlow<Int> = _dealerTokens

    private val _showLossPopup = MutableStateFlow(false)
    val showLossPopup: StateFlow<Boolean> = _showLossPopup

    init {
        startNewGame()
    }

    fun startNewGame() {
        _isDealerHidden.value = true // cacher la deuxième carte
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

            // Mettre à jour les cartes tirées
            listOf(allCards[0], allCards[1], allCards[2], allCards[3]).forEach { card ->
                _cardCounts.value[card.value] = (_cardCounts.value[card.value] ?: 0) - 1
            }

            val playerHasBlackjack = isBlackjack(_playerCards.value)
            val dealerHasBlackjack = isBlackjack(_dealerCards.value)

            when {
                playerHasBlackjack && dealerHasBlackjack -> {
                    _isDealerHidden.value = false
                    _gameResult.value = "Égalité : deux Blackjacks !"
                }
                playerHasBlackjack -> {
                    _isDealerHidden.value = false
                    _gameResult.value = "Blackjack du joueur !"
                    exchangeTokens(winner = "player", blackjack = true)
                }
                dealerHasBlackjack -> {
                    _isDealerHidden.value = false
                    _gameResult.value = "Blackjack du croupier !"
                    exchangeTokens(winner = "dealer")
                }
            }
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
                    ).also {
                        _cardCounts.value[it.value] = (_cardCounts.value[it.value] ?: 0) - 1
                    }
                }
                _playerCards.value = _playerCards.value + newCards
            }
        }
    }

    fun stand() {
        viewModelScope.launch {
            while (calculatePoints(_dealerCards.value) < 17) {
                drawCardForDealer()
            }

            _isDealerHidden.value = false

            val playerScore = calculatePoints(_playerCards.value)
            val dealerScore = calculatePoints(_dealerCards.value)

            _playerPoints.value = playerScore
            _dealerPoints.value = dealerScore

            _gameResult.value = when {
                playerScore > 21 -> {
                    exchangeTokens(winner = "dealer")
                    "Le croupier gagne"
                }
                dealerScore > 21 -> {
                    exchangeTokens(winner = "player")
                    "Le joueur gagne"
                }
                playerScore > dealerScore -> {
                    exchangeTokens(winner = "player")
                    "Le joueur gagne"
                }
                playerScore < dealerScore -> {
                    exchangeTokens(winner = "dealer")
                    "Le croupier gagne"
                }
                else -> "Égalité"

            }

        }
    }

    private fun exchangeTokens(winner: String, blackjack: Boolean = false) {
        val betAmount = bet.value
        val gain = if (blackjack) betAmount * 2 else betAmount
        if (winner == "player") {
            _playerTokens.value += betAmount
            _dealerTokens.value -= betAmount
        } else {
            _playerTokens.value -= betAmount
            _dealerTokens.value += betAmount
            _showLossPopup.value = true
        }
    }

    private fun hideLossPopup() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000) // pop‑up visible 2 secondes
            _showLossPopup.value = false
        }
    }

    fun nextRound() {
        _playerCards.value = emptyList()
        _dealerCards.value = emptyList()
        _deckId.value = null
        _gameResult.value = ""
        _playerAceChoice.value = null
        _showLossPopup.value = false
        _isDealerHidden.value = true // ← important !
        startNewGame()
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

        // Si le joueur choisit une valeur spécifique pour l'As
        _playerAceChoice.value?.let { aceValue ->
            total -= aces * 11
            total += aces * aceValue
        }

        return total
    }

    fun chooseAceValue(value: Int) {
        _playerAceChoice.value = value
    }

    private suspend fun drawCardForDealer() {
        _deckId.value?.let { id ->
            val drawResponse = deckApi.drawCards(id, 1)
            val newCards = drawResponse.cards.map { apiCard ->
                Card(
                    image = apiCard.image,
                    value = apiCard.value,
                    suit = apiCard.suit,
                    code = apiCard.code
                ).also {
                    _cardCounts.value[it.value] = (_cardCounts.value[it.value] ?: 0) - 1
                }
            }
            _dealerCards.value = _dealerCards.value + newCards
        }
    }

    private fun isBlackjack(cards: List<Card>): Boolean {
        if (cards.size != 2) return false
        val values = cards.map { it.value }
        val hasAce = "ACE" in values
        val hasTenValue = values.any { it in listOf("10", "KING", "QUEEN", "JACK") }
        return hasAce && hasTenValue
    }

    // --- Statistiques / probabilités ---
    private val _cardCounts = MutableStateFlow(mutableMapOf<String, Int>())
    val cardCounts: StateFlow<Map<String, Int>> = _cardCounts

    private val _probabilities = MutableStateFlow<Map<String, Double>>(emptyMap())
    val probabilities: StateFlow<Map<String, Double>> = _probabilities

    private val initialCounts = mutableMapOf(
        "AS" to 28,
        "2" to 28,
        "3" to 28,
        "4" to 28,
        "5" to 28,
        "6" to 28,
        "7" to 28,
        "8" to 28,
        "9" to 28,
        "10" to 112
    )

    init {
        resetCardCounts()
        startNewGame()
    }

    private fun resetCardCounts() {
        _cardCounts.value = initialCounts.toMutableMap()
        updateProbabilities()
    }

    private fun updateCardCounts(cards: List<Card>) {
        val counts = _cardCounts.value.toMutableMap()
        for (card in cards) {
            counts[card.value] = (counts[card.value] ?: 0) - 1
        }
        _cardCounts.value = counts
        updateProbabilities()
    }

    private fun updateProbabilities() {
        val counts = _cardCounts.value
        val totalCardsLeft = counts.values.sum()
        _probabilities.value = counts.mapValues { (_, count) ->
            if (totalCardsLeft > 0) (count.toDouble() / totalCardsLeft) * 100 else 0.0
        }
    }

    fun getCardProbabilities(): Map<String, Double> = _probabilities.value

}
