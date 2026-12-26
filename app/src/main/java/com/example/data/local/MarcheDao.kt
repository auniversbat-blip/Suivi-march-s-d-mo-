package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.MarcheEntity
import com.example.data.model.MarcheWithChecklist
import kotlinx.coroutines.flow.Flow

@Dao
interface MarcheDao {
    @Transaction
    @Query("SELECT * FROM marches ORDER BY reference ASC")
    fun observeAllWithChecklist(): Flow<List<MarcheWithChecklist>>

    @Transaction
    @Query("SELECT * FROM marches WHERE id = :id LIMIT 1")
    fun observeByIdWithChecklist(id: Long): Flow<MarcheWithChecklist?>

    @Query("SELECT COUNT(*) FROM marches")
    suspend fun countMarches(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarche(marche: MarcheEntity): Long

    @Update
    suspend fun updateMarche(marche: MarcheEntity)

    @Query("DELETE FROM marches WHERE id = :id")
    suspend fun deleteMarcheById(id: Long)

    @Query("DELETE FROM marches")
    suspend fun clearAllMarches()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklistItems(items: List<ChecklistItemEntity>)

    @Query("UPDATE checklist_items SET statut = :statut WHERE id = :itemId")
    suspend fun updateChecklistStatus(itemId: Long, statut: String)

    @Transaction
    suspend fun replaceAllWithSeed(
        entries: List<Pair<MarcheEntity, List<String>>>
    ) {
        clearAllMarches()
        entries.forEach { (marche, statuses) ->
            val marcheId = insertMarche(marche)
            val items = com.example.data.model.DemoSeedData.CHECKLIST_LABELS.mapIndexed { index, label ->
                ChecklistItemEntity(
                    marcheId = marcheId,
                    ordre = index + 1,
                    libelle = label,
                    statut = statuses.getOrElse(index) {
                        com.example.data.model.ChecklistStatus.MANQUANTE.storageValue
                    }
                )
            }
            insertChecklistItems(items)
        }
    }

    @Transaction
    suspend fun insertMarcheWithChecklist(
        marche: MarcheEntity,
        checklistStatuses: List<String>
    ): Long {
        val marcheId = insertMarche(marche)
        val items = com.example.data.model.DemoSeedData.CHECKLIST_LABELS.mapIndexed { index, label ->
            ChecklistItemEntity(
                marcheId = marcheId,
                ordre = index + 1,
                libelle = label,
                statut = checklistStatuses.getOrElse(index) {
                    com.example.data.model.ChecklistStatus.MANQUANTE.storageValue
                }
            )
        }
        insertChecklistItems(items)
        return marcheId
    }
}
