package com.example.tp1blackjack.data.api

// -------------------- Réponse lors de la création d’un nouveau deck --------------------
data class DeckResponse(
    val success: Boolean, // indique si la requête a réussi
    val deck_id: String, // identifiant unique du deck créé
    val shuffled: Boolean, // true si le deck a été mélangé
    val remaining: Int // nombre de cartes restantes dans le deck (devrait être 52 * deck_count)

)

// -------------------- Réponse lors du tirage de cartes --------------------
data class DrawResponse(
    val success: Boolean, // true si le tirage a réussi
    val deck_id: String, // l’ID du deck utilisé
    val cards: List<ApiCard>, // liste des cartes tirées
    val remaining: Int // nombre de cartes restantes dans le deck
)

// -------------------- Représentation d’une carte reçue de l’API --------------------
data class ApiCard(
    val code: String, // code unique de la carte (ex: "AS", "0H")
    val image: String, // URL de l’image de la carte
    val value: String, // valeur de la carte ("ACE", "2", ... "KING")
    val suit: String // couleur de la carte ("HEARTS", "SPADES", etc.)
)