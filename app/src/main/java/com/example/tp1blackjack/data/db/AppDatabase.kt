package com.example.tp1blackjack.data.db


import androidx.room.Database
import androidx.room.RoomDatabase

// -------------------- Définition de la base de données Room --------------------

@Database(
    entities = [CardCount::class],  // Liste des entités (tables) de la base
    version = 1) // Version de la base, utile pour les migrations futures
abstract class AppDatabase : RoomDatabase() {

    // Fournit l'accès au DAO pour la table card_count
    abstract fun cardCountDao(): CardCountDao
}