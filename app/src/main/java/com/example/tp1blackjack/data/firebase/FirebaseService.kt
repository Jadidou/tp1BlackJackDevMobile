package com.example.tp1blackjack.data.firebase

import com.google.firebase.Firebase
import com.google.firebase.database.database


object FirebaseService {
    private val blackjackReference = Firebase.database.reference.child("BlackJack")

    // --------------------------
    // Statistiques globales par deck
    // --------------------------
    fun incrementCardsDrawn(deckId: String) {
        val ref = blackjackReference.child(deckId).child("cardsDrawn")
        ref.runTransaction(object : com.google.firebase.database.Transaction.Handler {
            override fun doTransaction(currentData: com.google.firebase.database.MutableData): com.google.firebase.database.Transaction.Result {
                val current = currentData.getValue(Int::class.java) ?: 0
                currentData.value = current + 1
                return com.google.firebase.database.Transaction.success(currentData)
            }
            override fun onComplete(
                error: com.google.firebase.database.DatabaseError?,
                committed: Boolean,
                currentData: com.google.firebase.database.DataSnapshot?
            ) { }
        })
    }

    fun incrementHoldClicks(deckId: String) {
        val ref = blackjackReference.child(deckId).child("holdClicks")
        ref.runTransaction(object : com.google.firebase.database.Transaction.Handler {
            override fun doTransaction(currentData: com.google.firebase.database.MutableData): com.google.firebase.database.Transaction.Result {
                val current = currentData.getValue(Int::class.java) ?: 0
                currentData.value = current + 1
                return com.google.firebase.database.Transaction.success(currentData)
            }
            override fun onComplete(
                error: com.google.firebase.database.DatabaseError?,
                committed: Boolean,
                currentData: com.google.firebase.database.DataSnapshot?
            ) { }
        })
    }

    fun setDeckTotal(deckId: String, totalCards: Int) {
        blackjackReference.child(deckId).child("totalCards").setValue(totalCards)
    }

    fun setDeckRemaining(deckId: String, remainingCards: Int) {
        blackjackReference.child(deckId).child("remainingCards").setValue(remainingCards)
    }

    // --------------------------
    // Gestion du temps de jeu (approximatif)
    // --------------------------
    private var sessionStartTime: Long = 0

    fun onStartSession(deckId: String) {
        sessionStartTime = System.currentTimeMillis()
    }

    fun onStopSession(deckId: String) {
        val sessionEndTime = System.currentTimeMillis()
        val sessionDuration = sessionEndTime - sessionStartTime // en ms
        val hoursPlayed = sessionDuration / (1000 * 60 * 60.0) // convertir en heures

        val ref = blackjackReference.child(deckId).child("hoursPlayed")
        ref.runTransaction(object : com.google.firebase.database.Transaction.Handler {
            override fun doTransaction(currentData: com.google.firebase.database.MutableData): com.google.firebase.database.Transaction.Result {
                val current = currentData.getValue(Double::class.java) ?: 0.0
                currentData.value = current + hoursPlayed
                return com.google.firebase.database.Transaction.success(currentData)
            }

            override fun onComplete(
                error: com.google.firebase.database.DatabaseError?,
                committed: Boolean,
                currentData: com.google.firebase.database.DataSnapshot?
            ) { }
        })
    }
}