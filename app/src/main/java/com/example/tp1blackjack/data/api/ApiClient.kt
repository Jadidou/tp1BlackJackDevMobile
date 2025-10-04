package com.example.tp1blackjack.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    val deckApi: DeckApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://deckofcardsapi.com/") // important : sans répéter "api/deck/"
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DeckApi::class.java)
    }
}