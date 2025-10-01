package com.example.tp1blackjack.util

import com.example.tp1blackjack.data.model.Card

object HandEvaluator {
    fun calculateScore(cards: List<Card>): Int {
        var total = 0
        var aces = 0

        for (card in cards) {
            total += when (card.value) {
                "KING", "QUEEN", "JACK" -> 10
                "ACE" -> {
                    aces++
                    11
                }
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