package com.example.tp1blackjack.ui.theme.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp1blackjack.data.api.DeckApi
import com.example.tp1blackjack.data.firebase.FirebaseService
import com.example.tp1blackjack.data.model.Card
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ViewModel principal pour la logique du jeu de blackjack
class GameViewModel(private val deckApi: DeckApi, private val bet: StateFlow<Int>) : ViewModel() {

    // -------------------- États principaux --------------------
    // Cartes du joueur affichées (pour UI simple)
    private val _playerCards = MutableStateFlow<List<Card>>(emptyList())
    val playerCards: StateFlow<List<Card>> = _playerCards

    // Liste de mains (permet le split)
    private val _playerHands = MutableStateFlow<List<List<Card>>>(listOf(emptyList()))
    val playerHands: StateFlow<List<List<Card>>> = _playerHands

    // Index de la main active
    private val _activeHandIndex = MutableStateFlow(0)
    val activeHandIndex: StateFlow<Int> = _activeHandIndex

    // Cartes du croupier
    private val _dealerCards = MutableStateFlow<List<Card>>(emptyList())
    val dealerCards: StateFlow<List<Card>> = _dealerCards

    // Identifiant du deck actuel
    private val _deckId = MutableStateFlow<String?>(null)
    val deckId: StateFlow<String?> = _deckId

    // Loading indicator pour UI
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Résultat du jeu (gagné, perdu, égalité)
    private val _gameResult = MutableStateFlow("")
    val gameResult: StateFlow<String> = _gameResult

    // Valeur choisie par le joueur pour l’As
    private val _playerAceChoice = MutableStateFlow<Int?>(null)
    val playerAceChoice: StateFlow<Int?> = _playerAceChoice

    // Booléen pour cacher/montrer la deuxième carte du croupier
    private val _isDealerHidden = MutableStateFlow(true)
    val isDealerHidden: StateFlow<Boolean> = _isDealerHidden

    // Points joueur et croupier
    private val _playerPoints = MutableStateFlow(0)
    val playerPoints: StateFlow<Int> = _playerPoints

    private val _dealerPoints = MutableStateFlow(0)
    val dealerPoints: StateFlow<Int> = _dealerPoints

    // Jetons du joueur et du croupier
    private val _playerTokens = MutableStateFlow(1000)
    val playerTokens: StateFlow<Int> = _playerTokens

    private val _dealerTokens = MutableStateFlow(1000)
    val dealerTokens: StateFlow<Int> = _dealerTokens

    // Popup pour afficher une perte
    private val _showLossPopup = MutableStateFlow(false)
    val showLossPopup: StateFlow<Boolean> = _showLossPopup

    // -------------------- Statistiques et probabilités --------------------
    private val _cardCounts = MutableStateFlow(mutableMapOf<String, Int>()) // compte des cartes restantes
    val cardCounts: StateFlow<Map<String, Int>> = _cardCounts
    private val _probabilities = MutableStateFlow<Map<String, Double>>(emptyMap()) // probabilités de tirer chaque carte
    val probabilities: StateFlow<Map<String, Double>> = _probabilities

    // Compteur initial des cartes pour reset
    private val initialCounts = mutableMapOf(
        "ACE" to 28,
        "2" to 28,
        "3" to 28,
        "4" to 28,
        "5" to 28,
        "6" to 28,
        "7" to 28,
        "8" to 28,
        "9" to 28,
        "10" to 112 // 10 + cartes figures combinées
    )

    // -------------------- Init --------------------
    init {
        resetCardCounts() // initialise les compteurs de cartes
        startNewGame() // démarre une nouvelle partie
    }

    // Réinitialise les compteurs de cartes et met à jour les probabilités
    private fun resetCardCounts() {
        _cardCounts.value = initialCounts.toMutableMap()
        updateProbabilities()
    }

    // Met à jour les compteurs selon les cartes tirées
    private fun updateCardCounts(cards: List<Card>) {
        val counts = _cardCounts.value.toMutableMap()
        for (card in cards) {
            val key = when (card.value) {
                "KING", "QUEEN", "JACK" -> "10" // treat face cards as 10
                else -> card.value
            }
            counts[key] = (counts[key] ?: 0) - 1
        }
        _cardCounts.value = counts
        updateProbabilities()
    }

    // Calcule les probabilités pour chaque carte
    private fun updateProbabilities() {
        val counts = _cardCounts.value
        val total = counts.values.sum()
        _probabilities.value = counts.mapValues { (_, c) -> if (total > 0) (c.toDouble() / total) * 100 else 0.0 }
    }

    // Synchronise la main active avec _playerCards pour UI
    private fun syncPlayerCardsFromHands() {
        val active = _playerHands.value.getOrNull(_activeHandIndex.value)
        _playerCards.value = active ?: emptyList()
    }

    // Variables internes pour statistiques et session
    private var cardsDrawn: Int = 0
    private var holdClicks: Int = 0
    private var sessionStartTime: Long = 0L

    // -------------------- Fonctionnalités du jeu --------------------
    // Démarre une nouvelle partie
    fun startNewGame() {
        _isDealerHidden.value = true
        _playerHands.value = listOf(emptyList())
        _activeHandIndex.value = 0
        _playerCards.value = emptyList()
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val deckResponse = deckApi.newDeck()
                _deckId.value = deckResponse.deck_id

                sessionStartTime = System.currentTimeMillis()
                cardsDrawn = 0
                holdClicks = 0

                FirebaseService.setDeckTotal(_deckId.value!!, 52) // deck complet
                FirebaseService.setDeckRemaining(_deckId.value!!, 52)
                FirebaseService.onStartSession(_deckId.value!!) // début session

                drawInitialCards()
            } catch (e: Exception) {
                _gameResult.value = "Erreur réseau: ${e.message}"
                println("DEBUG: drawInitialCards exception: ${e.stackTraceToString()}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Tire les 4 cartes initiales (2 joueur, 2 croupier)
    private suspend fun drawInitialCards() {
        _deckId.value?.let { id ->
            val drawResponse = deckApi.drawCards(id, 4)
            val all = drawResponse.cards.map { api ->
                Card(api.image, api.value, api.suit, api.code)
            }

            _playerHands.value = listOf(listOf(all[0], all[2]))
            _dealerCards.value = listOf(all[1], all[3])
            syncPlayerCardsFromHands()
            updateCardCounts(listOf(all[0], all[1], all[2], all[3]))

            // 🔹 LOG
            all.forEach { println("DEBUG card loaded: ${it.value}, ${it.image}") }

            checkInitialBlackjack()
        }
    }

    // Tirer une carte pour le joueur
    fun hit() {
        viewModelScope.launch {
            _deckId.value?.let { id ->
                val drawResponse = deckApi.drawCards(id, 1)
                val api = drawResponse.cards.first()
                val newCard = Card(image = api.code, value = api.value, suit = api.suit, code = api.image)

                // Met à jour la main active
                val updated = _playerHands.value.mapIndexed { idx, hand ->
                    if (idx == _activeHandIndex.value) hand + newCard else hand
                }
                _playerHands.value = updated

                syncPlayerCardsFromHands()
                updateCardCounts(listOf(newCard))

                println("DEBUG VM hit -> newCard=${newCard.code}, playerHands=${_playerHands.value}")

                // --- Firebase ---
                cardsDrawn++
                FirebaseService.incrementCardsDrawn(id)
                FirebaseService.setDeckRemaining(id, calculateRemainingCards())
            }
        }
    }

    // Calcule le nombre de cartes restantes
    private fun calculateRemainingCards(): Int {
        return _cardCounts.value.values.sum()
    }

    // Vérifie si le split est possible
    fun canSplit(): Boolean {
        val hand = _playerHands.value.getOrNull(_activeHandIndex.value) ?: return false
        return hand.size == 2 && hand[0].value == hand[1].value
    }

    // Sélectionne une main (utile après split)
    fun selectHand(index: Int) {
        if (index in _playerHands.value.indices) {
            _activeHandIndex.value = index
            syncPlayerCardsFromHands()
            println("DEBUG: main sélectionnée = ${index + 1}")
        }
    }

    private val _splitDone = MutableStateFlow(false)
    val splitDone: StateFlow<Boolean> = _splitDone

    // Effectue un split
    fun split() {
        if (!canSplit()) return

        val hand = _playerHands.value[_activeHandIndex.value]
        val c1 = hand[0]
        val c2 = hand[1]

        // Crée deux mains séparées
        val newHands = listOf(listOf(c1), listOf(c2))
        _playerHands.value = newHands
        _activeHandIndex.value = 0
        syncPlayerCardsFromHands()

        _splitDone.value = true // indique que le split a été fait

        println("DEBUG VM split -> playerHands=${_playerHands.value}")
    }

    // Ne pas faire de split
    fun skipSplit() {
        // keep the current single hand (no action)
        _playerHands.value = listOf(_playerHands.value.getOrNull(_activeHandIndex.value) ?: emptyList())
        _activeHandIndex.value = 0
        syncPlayerCardsFromHands()
    }

    // Arrêter le jeu
    fun stand() {
            val activeHand = _playerHands.value.getOrNull(_activeHandIndex.value) ?: return

            viewModelScope.launch {
                // Dealer joue tant qu'il a moins de 17 points
                while (calculatePoints(_dealerCards.value) < 17) {
                    drawCardForDealer()
                }
                // Montre la main du croupier
                _isDealerHidden.value = false

                val dealerScore = calculatePoints(_dealerCards.value)
                _dealerPoints.value = dealerScore

                val playerScore = calculatePoints(activeHand)
                _playerPoints.value = playerScore

                // Détermine le résultat de la partie
                val result = when {
                    playerScore > 21 -> "Le croupier gagne"
                    dealerScore > 21 -> "Le joueur gagne"
                    playerScore > dealerScore -> "Le joueur gagne"
                    playerScore < dealerScore -> "Le croupier gagne"
                    else -> "Égalité"
                }

                _gameResult.value = result

                // Échange des jetons en fonction du gagnant
                if (result.contains("joueur")) exchangeTokens("player") else exchangeTokens("dealer")

                // --- Firebase ---
            holdClicks++
            FirebaseService.incrementHoldClicks(_deckId.value!!)
            FirebaseService.setDeckRemaining(_deckId.value!!, calculateRemainingCards())

            println("DEBUG Firebase: deck=$deckId, remaining=${calculateRemainingCards()}")
        }
    }

    // -------------------- Gestion des jetons --------------------
    private fun exchangeTokens(winner: String, blackjack: Boolean = false) {
        val betAmount = bet.value
        if (winner == "player") {
            _playerTokens.value += betAmount
            _dealerTokens.value -= betAmount
        } else {
            _playerTokens.value -= betAmount
            _dealerTokens.value += betAmount
            _showLossPopup.value = true // popup perte joueur
        }
    }

    // -------------------- Préparer la prochaine manche --------------------
    fun nextRound() {
        // Réinitialise toutes les mains et variables de session
        _playerHands.value = listOf(emptyList())
        _activeHandIndex.value = 0
        _playerCards.value = emptyList()
        _dealerCards.value = emptyList()
        _deckId.value = null
        _gameResult.value = ""
        _playerAceChoice.value = null
        _showLossPopup.value = false
        _splitDone.value = false
        startNewGame() // démarre une nouvelle partie
    }

    // -------------------- Calcul des points d'une main --------------------
    fun calculatePoints(cards: List<Card>): Int {
        var total = 0
        var aces = 0
        // Somme des valeurs avec gestion des As
        for (card in cards) {
            total += when (card.value) {
                "ACE" -> { aces++; 11 } // compté comme 11 par défaut
                "KING", "QUEEN", "JACK" -> 10
                else -> card.value.toIntOrNull() ?: 0
            }
        }
        // Ajuste les As si total > 21
        while (total > 21 && aces > 0) {
            total -= 10
            aces--
        }
        _playerAceChoice.value?.let { aceValue ->
            // Applique la valeur choisie par le joueur pour l'As
            total -= aces * 11
            total += aces * aceValue
        }
        return total
    }

    // choix de la valeur de l'As par le joueur
    fun chooseAceValue(value: Int) { _playerAceChoice.value = value }

    // -------------------- Tirer une carte pour le croupier --------------------
    private suspend fun drawCardForDealer() {
        _deckId.value?.let { id ->
            val drawResponse = deckApi.drawCards(id, 1)
            val new = drawResponse.cards.map { api -> Card(api.image, api.value, api.suit, api.code) }
            _dealerCards.value = _dealerCards.value + new
            updateCardCounts(new) // met à jour le compteur et probabilités
            println("DEBUG VM drawCardForDealer -> dealer=${_dealerCards.value}")
        }
    }

    // Récupérer les probabilités des cartes restantes
    fun getCardProbabilities(): Map<String, Double> = _probabilities.value

    // -------------------- Vérifie si un blackjack initial est présent --------------------
    private fun checkInitialBlackjack() {
        val playerHand = _playerHands.value.firstOrNull() ?: return
        val dealerHand = _dealerCards.value

        // Détecte si une main est Blackjack
        fun isBlackjack(hand: List<Card>): Boolean {
            if (hand.size != 2) return false
            val values = hand.map { it.value }
            return (values.contains("ACE") && values.any { it == "10" || it == "KING" || it == "QUEEN" || it == "JACK" })
        }

        val playerBJ = isBlackjack(playerHand)
        val dealerBJ = isBlackjack(dealerHand)

        // Détermine le résultat selon Blackjack
        when {
            playerBJ && dealerBJ -> {
                _gameResult.value = "Égalité (Blackjack pour les deux)"
            }
            playerBJ -> {
                _gameResult.value = "Blackjack ! Vous gagnez !"
                exchangeTokens("player", blackjack = true)
            }
            dealerBJ -> {
                _gameResult.value = "Le croupier a Blackjack ! Vous perdez !"
                exchangeTokens("dealer", blackjack = true)
            }
        }

        // Montre toujours les cartes du croupier si Blackjack
        if (playerBJ || dealerBJ) {
            _isDealerHidden.value = false
        }
    }
}
