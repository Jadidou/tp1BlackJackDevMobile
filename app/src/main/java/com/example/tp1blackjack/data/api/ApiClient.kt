package com.example.tp1blackjack.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Singleton lazy de DeckApi
    val deckApi: DeckApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://deckofcardsapi.com/") // important : sans répéter "api/deck/", Base URL principale
            .addConverterFactory(GsonConverterFactory.create()) // Convertit JSON -> data classes
            .build()
            .create(DeckApi::class.java) // Création de l’implémentation Retrofit de DeckApi
    }
}