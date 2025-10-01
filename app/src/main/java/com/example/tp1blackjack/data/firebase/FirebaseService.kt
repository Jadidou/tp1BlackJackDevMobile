package com.example.tp1blackjack.data.firebase

import com.google.firebase.Firebase
import com.google.firebase.database.database


object FirebaseService {
    private val blackjackReference = Firebase.database.reference.child("BlackJack")

    fun logDeck(deckId: String, key: String, propertyValue: Any) {
        blackjackReference.child(deckId).child(key).setValue(propertyValue)
    }
}