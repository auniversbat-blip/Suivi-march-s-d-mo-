package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ChecklistStatus(val storageValue: String, val labelFr: String) {
    RECUE("RECUE", "Reçue"),
    MANQUANTE("MANQUANTE", "Manquante"),
    NA("NA", "N/A");

    companion object {
        fun fromStorage(value: String): ChecklistStatus {
            return entries.firstOrNull { it.storageValue == value } ?: MANQUANTE
        }
    }
}

@Entity(
    tableName = "checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = MarcheEntity::class,
            parentColumns = ["id"],
            childColumns = ["marcheId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["marcheId"])]
)
data class ChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val marcheId: Long,
    val ordre: Int,
    val libelle: String,
    val statut: String = ChecklistStatus.MANQUANTE.storageValue
) {
    val statusEnum: ChecklistStatus
        get() = ChecklistStatus.fromStorage(statut)
}
