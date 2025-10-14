package com.example.tp1blackjack.ui.theme.bet

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// -------------------- ViewModel pour gérer les mises --------------------
class BetViewModel : ViewModel() {

    // Jetons totaux du joueur, encapsulés dans un StateFlow pour réactivité
    private val _tokens = MutableStateFlow(1000)
    val tokens: StateFlow<Int> = _tokens // exposé en lecture seule à l'UI

    // Mise actuelle du joueur
    private val _bet = MutableStateFlow(10)
    val bet: StateFlow<Int> = _bet // exposé en lecture seule à l'UI

    // -------------------- Méthodes --------------------

    // Met à jour la mise actuelle si elle est comprise entre 1 et 100
    fun setBet(amount: Int) {
        if (amount in 1..100) _bet.value = amount
    }

    // Appliquer un gain
    // blackjack = true → gain doublé
    fun applyWin(blackjack: Boolean = false) {
        _tokens.value += if (blackjack) _bet.value * 2 else _bet.value
    }

    // Appliquer une perte
    fun applyLoss() {
        _tokens.value -= _bet.value
    }
}