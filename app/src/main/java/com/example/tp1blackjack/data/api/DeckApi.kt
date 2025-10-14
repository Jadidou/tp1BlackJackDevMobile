package com.example.tp1blackjack.data.api


import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DeckApi {

    // -------------------- Créer un nouveau deck --------------------
    // GET https://deckofcardsapi.com/api/deck/new/shuffle/?deck_count=1
    // `deckCount` permet de créer plusieurs jeux de cartes si nécessaire (par défaut 1)
    @GET("api/deck/new/shuffle/")
    suspend fun newDeck(@Query("deck_count") deckCount: Int = 1): DeckResponse // Retourne un DeckResponse qui contient deck_id, remaining, etc.

    // -------------------- Piger des cartes dans un deck existant --------------------
    // GET https://deckofcardsapi.com/api/deck/{deck_id}/draw/?count=2
    // `deckId` : l'identifiant du deck créé précédemment
    // `count` : nombre de cartes à tirer
    @GET("api/deck/{deck_id}/draw/")
    suspend fun drawCards(
        @Path("deck_id") deckId: String, // remplace {deck_id} dans l'URL
        @Query("count") count: Int  // nombre de cartes à tirer
    ): DrawResponse // Retourne DrawResponse contenant la liste des cartes tirées et remaining
}