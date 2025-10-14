package com.example.tp1blackjack.data.db

import androidx.room.*

// -------------------- Data Access Object pour la table card_count --------------------
@Dao
interface CardCountDao {

    // Récupère toutes les entrées de la table "card_count"
    @Query("SELECT * FROM card_count")
    suspend fun getAll(): List<CardCount>

    // Insère une nouvelle entrée ou remplace l'existante si la clé primaire (value) est déjà présente
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: CardCount)

    // Incrémente de 1 le champ 'count' pour la carte ayant la valeur spécifiée
    @Query("UPDATE card_count SET count = count + 1 WHERE value = :value")
    suspend fun increment(value: String)
}
