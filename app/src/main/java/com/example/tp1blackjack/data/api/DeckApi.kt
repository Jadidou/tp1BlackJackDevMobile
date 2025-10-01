package com.example.tp1blackjack.data.api


import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DeckApi {
    @GET("api/deck/new/shuffle/")
    suspend fun newDeck(@Query("deck_count") deckCount: Int = 1): DeckResponse

    @GET("api/deck/{deck_id}/draw/")
    suspend fun drawCards(
        @Path("deck_id") deckId: String,
        @Query("count") count: Int
    ): DrawResponse
}