package com.example.tp1blackjack.data.repository

import com.example.tp1blackjack.data.db.CardCountDao
import com.example.tp1blackjack.data.api.RetrofitInstance

class DeckRepository(private val dao: CardCountDao) {

    suspend fun getNewDeck() = RetrofitInstance.api.newDeck()

    suspend fun drawCards(deckId: String, count: Int) =
        RetrofitInstance.api.drawCards(deckId, count)

    suspend fun saveCard(value: String) = dao.increment(value)

    suspend fun getStats() = dao.getAll()
}
