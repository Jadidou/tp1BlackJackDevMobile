package com.example.tp1blackjack.data.db


import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CardCount::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardCountDao(): CardCountDao
}