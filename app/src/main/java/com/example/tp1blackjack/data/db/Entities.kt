package com.example.tp1blackjack.data.db


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "card_count")
data class CardCount(
    @PrimaryKey val value: String, // "2", "3", ..., "A"
    val count: Int
)