package com.example.tp1blackjack.data.model

// -------------------- Représentation d'une carte --------------------
data class Card(
    val code: String, // Code unique de la carte (ex: "AS", "10H", "KD")
    val value: String, // Valeur nominale de la carte (ex: "ACE", "2", "KING")
    val suit: String, // Couleur ou symbole (ex: "HEARTS", "DIAMONDS")
    val image: String // URL ou chemin vers l'image de la carte
)
