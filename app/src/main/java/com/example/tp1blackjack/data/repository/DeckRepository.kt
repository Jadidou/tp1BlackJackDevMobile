package com.example.tp1blackjack.data.repository

import com.example.tp1blackjack.data.db.CardCountDao
import com.example.tp1blackjack.data.api.RetrofitInstance

// -------------------- Repository pour gérer le deck --------------------
class DeckRepository(private val dao: CardCountDao) {

    // Récupérer un nouveau deck depuis l'API
    suspend fun getNewDeck() = RetrofitInstance.api.newDeck()

    // Tirer un nombre donné de cartes depuis un deck existant via l'API
    suspend fun drawCards(deckId: String, count: Int) =
        RetrofitInstance.api.drawCards(deckId, count)

    // Sauvegarder une carte dans la base locale (incrémente son compteur)
    suspend fun saveCard(value: String) = dao.increment(value)

    // Récupérer toutes les statistiques locales des cartes
    suspend fun getStats() = dao.getAll()
}
