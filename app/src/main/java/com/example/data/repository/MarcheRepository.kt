package com.example.data.repository

import com.example.data.local.AppPreferences
import com.example.data.local.MarcheDao
import com.example.data.local.PreferencesManager
import com.example.data.model.ChecklistStatus
import com.example.data.model.DemoSeedData
import com.example.data.model.MarcheEntity
import com.example.data.model.MarcheWithChecklist
import com.example.util.DemoDate
import kotlinx.coroutines.flow.Flow

class MarcheRepository(
    private val dao: MarcheDao,
    private val preferencesManager: PreferencesManager
) {
    val allMarches: Flow<List<MarcheWithChecklist>> = dao.observeAllWithChecklist()
    val preferences: Flow<AppPreferences> = preferencesManager.preferencesFlow

    suspend fun ensureSeeded() {
        val prefs = preferencesManager.getSnapshot()
        if (!prefs.demoInitialized && dao.countMarches() == 0) {
            seedDemoDatabase()
        }
    }

    suspend fun resetDemo() {
        seedDemoDatabase()
        preferencesManager.resetPreferencesToDefaults()
    }

    private suspend fun seedDemoDatabase() {
        val seedPairs = DemoSeedData.entries().map { entry ->
            entry.marche to entry.statuses.map { it.storageValue }
        }
        dao.replaceAllWithSeed(seedPairs)
        preferencesManager.markDemoInitialized()
    }

    suspend fun createMarche(
        marche: MarcheEntity,
        checklistStatuses: List<ChecklistStatus> = List(DemoSeedData.CHECKLIST_LABELS.size) {
            ChecklistStatus.MANQUANTE
        }
    ): Long {
        return dao.insertMarcheWithChecklist(
            marche = marche.copy(updatedAt = System.currentTimeMillis()),
            checklistStatuses = checklistStatuses.map { it.storageValue }
        )
    }

    suspend fun updateMarche(marche: MarcheEntity) {
        dao.updateMarche(marche.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteMarche(id: Long) {
        dao.deleteMarcheById(id)
    }

    suspend fun updateChecklistStatus(itemId: Long, status: ChecklistStatus) {
        dao.updateChecklistStatus(itemId, status.storageValue)
    }

    suspend fun updateReferenceDate(date: DemoDate) {
        preferencesManager.updateReferenceDate(date)
    }

    suspend fun updateReportHeaders(organization: String, author: String) {
        preferencesManager.updateReportHeaders(organization, author)
    }
}
