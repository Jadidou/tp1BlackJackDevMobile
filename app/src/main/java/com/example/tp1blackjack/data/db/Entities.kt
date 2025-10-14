package com.example.tp1blackjack.data.db


import androidx.room.Entity
import androidx.room.PrimaryKey

// -------------------- Représentation d'un compteur de cartes --------------------
@Entity(tableName = "card_count") // Indique que cette classe correspond à la table "card_count" dans la base Room
data class CardCount(
    @PrimaryKey val value: String, // Valeur unique de la carte ("2", "3", ..., "ACE"). Sert de clé primaire.
    val count: Int // Nombre de cartes restantes de cette valeur dans le deck ou comptées pour les stats
)