package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "marches")
data class MarcheEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val reference: String,
    val commune: String,
    val entreprise: String,
    val objet: String,
    val montantDh: Long,
    val dateOsIso: String,
    val delaiMois: Int,
    val avancementPct: Int,
    val updatedAt: Long = System.currentTimeMillis()
)
