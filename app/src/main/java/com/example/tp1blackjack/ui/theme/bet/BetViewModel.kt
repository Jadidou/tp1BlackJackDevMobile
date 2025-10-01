package com.example.tp1blackjack.ui.theme.bet

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class BetViewModel : ViewModel() {
    private val _tokens = MutableStateFlow(1000)
    val tokens: StateFlow<Int> = _tokens

    private val _bet = MutableStateFlow(10)
    val bet: StateFlow<Int> = _bet

    fun setBet(amount: Int) {
        if (amount in 1..100) _bet.value = amount
    }

    fun applyWin(blackjack: Boolean = false) {
        _tokens.value += if (blackjack) _bet.value * 2 else _bet.value
    }

    fun applyLoss() {
        _tokens.value -= _bet.value
    }
}