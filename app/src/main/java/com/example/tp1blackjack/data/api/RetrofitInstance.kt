package com.example.tp1blackjack.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// -------------------- Singleton Retrofit --------------------
object RetrofitInstance {

    // L'URL de base de l'API "Deck of Cards"
    private const val BASE_URL = "https://deckofcardsapi.com/"

    // L'instance Retrofit est créée paresseusement (lazy) pour n'initialiser qu'une seule fois
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL) // URL de base de toutes les requêtes
            // Convertisseur Gson pour transformer le JSON de l'API en objets Kotlin
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Fournit une instance de l'interface DeckApi
    // C'est cette interface que ton Repository va utiliser pour faire des appels réseau
    val api: DeckApi by lazy {
        retrofit.create(DeckApi::class.java)
    }
}