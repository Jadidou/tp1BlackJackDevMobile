package com.example.tp1blackjack.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    // The base URL of the Deck of Cards API
    private const val BASE_URL = "https://deckofcardsapi.com/"

    // Use 'lazy' to create the Retrofit instance only when it's first needed.
    // This is an efficient way to initialize singletons.
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Add the Gson converter to parse JSON responses into your data classes (ApiCard, DeckResponse, etc.)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Create a public 'api' property that exposes the implementation of your DeckApi interface.
    // This is what your repository will call to make network requests.
    val api: DeckApi by lazy {
        retrofit.create(DeckApi::class.java)
    }
}