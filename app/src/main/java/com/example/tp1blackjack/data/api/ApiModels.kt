package com.example.tp1blackjack.data.api


data class DeckResponse(
    val success: Boolean,
    val deck_id: String,
    val shuffled: Boolean,
    val remaining: Int
)

data class DrawResponse(
    val success: Boolean,
    val deck_id: String,
    val cards: List<ApiCard>,
    val remaining: Int
)

data class ApiCard(
    val code: String,
    val image: String,
    val value: String,
    val suit: String
)