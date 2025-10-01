package com.example.tp1blackjack.data.db

import androidx.room.*

@Dao
interface CardCountDao {
    @Query("SELECT * FROM card_count")
    suspend fun getAll(): List<CardCount>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: CardCount)

    @Query("UPDATE card_count SET count = count + 1 WHERE value = :value")
    suspend fun increment(value: String)
}
