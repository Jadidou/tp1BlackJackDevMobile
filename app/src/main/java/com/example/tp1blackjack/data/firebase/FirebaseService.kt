package com.example.tp1blackjack.data.firebase

import com.google.firebase.Firebase
import com.google.firebase.database.database

// Singleton pour gérer les interactions avec Firebase Realtime Database
object FirebaseService {

    // Référence racine pour toutes les données liées au Blackjack
    private val blackjackReference = Firebase.database.reference.child("BlackJack")

    // --------------------------
    // Statistiques globales par deck
    // --------------------------

    // Incrémente le nombre total de cartes tirées pour un deck spécifique
    fun incrementCardsDrawn(deckId: String) {
        // Référence au noeud "cardsDrawn" pour ce deck
        val ref = blackjackReference.child(deckId).child("cardsDrawn")

        // Transaction pour incrémenter de manière sûre la valeur actuelle
        ref.runTransaction(object : com.google.firebase.database.Transaction.Handler {
            override fun doTransaction(currentData: com.google.firebase.database.MutableData): com.google.firebase.database.Transaction.Result {
                // Récupérer la valeur actuelle ou 0 si elle n'existe pas
                val current = currentData.getValue(Int::class.java) ?: 0
                // Ajouter 1 au compteur
                currentData.value = current + 1
                // Retourner le résultat de la transaction
                return com.google.firebase.database.Transaction.success(currentData)
            }
            override fun onComplete(
                error: com.google.firebase.database.DatabaseError?,
                committed: Boolean,
                currentData: com.google.firebase.database.DataSnapshot?
            ) { }
        })
    }

    // Incrémente le nombre de fois où le joueur clique sur "Hold" pour ce deck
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

    // Définit le nombre total de cartes pour un deck (ex : 52)
    fun setDeckTotal(deckId: String, totalCards: Int) {
        blackjackReference.child(deckId).child("totalCards").setValue(totalCards)
    }

    // Définit le nombre de cartes restantes pour un deck
    fun setDeckRemaining(deckId: String, remainingCards: Int) {
        blackjackReference.child(deckId).child("remainingCards").setValue(remainingCards)
    }

    // --------------------------
    // Gestion du temps de jeu (approximatif)
    // --------------------------

    // Stocke l'heure de début de la session en millisecondes
    private var sessionStartTime: Long = 0

    // Appelé au début de la session pour mémoriser le timestamp
    fun onStartSession(deckId: String) {
        sessionStartTime = System.currentTimeMillis()
    }

    // Appelé à la fin de la session pour calculer et enregistrer le temps de jeu
    fun onStopSession(deckId: String) {
        val sessionEndTime = System.currentTimeMillis()
        val sessionDuration = sessionEndTime - sessionStartTime // en ms
        val hoursPlayed = sessionDuration / (1000 * 60 * 60.0) // convertir en heures

        val ref = blackjackReference.child(deckId).child("hoursPlayed")
        // Transaction pour ajouter le temps de jeu à la valeur existante
        ref.runTransaction(object : com.google.firebase.database.Transaction.Handler {
            override fun doTransaction(currentData: com.google.firebase.database.MutableData): com.google.firebase.database.Transaction.Result {
                // Récupérer le temps actuel ou 0.0 si inexistant
                val current = currentData.getValue(Double::class.java) ?: 0.0
                // Ajouter le temps de jeu de cette session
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