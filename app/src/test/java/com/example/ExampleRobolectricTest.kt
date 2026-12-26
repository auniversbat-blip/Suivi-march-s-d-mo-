package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.ChecklistStatus
import com.example.data.model.MarcheEntity
import com.example.data.model.MarcheStatut
import com.example.data.repository.MarcheRepository
import com.example.util.DemoDate
import com.example.util.ReportExporter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: MarcheRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MarcheRepository(db.marcheDao(), PreferencesManager(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `acceptance tests - seed, update progress, checklist, create delete, report, and reset`() = runTest {
        val ref = DemoDate.DEFAULT_DEMO_REF

        // 1. Seed initial : 6 marchés, 2 achevés, 2 en retard
        repository.resetDemo()
        var list = repository.allMarches.first()
        assertEquals(6, list.size)
        assertEquals(2, list.count { it.statut(ref) == MarcheStatut.ACHEVE })
        assertEquals(2, list.count { it.statut(ref) == MarcheStatut.EN_RETARD })

        // 2. Badge retard exact sur les marchés expirés non achevés
        val m03 = list.first { it.marche.reference == "03/2099" }
        val m06 = list.first { it.marche.reference == "06/2099" }
        assertEquals(196, m03.retardJours(ref))
        assertEquals(14, m06.retardJours(ref))

        // 4. Modifier 03/2099 à 100 % => devient Achevé et n'est plus en retard
        repository.updateMarche(m03.marche.copy(avancementPct = 100))
        list = repository.allMarches.first()
        val updated03 = list.first { it.marche.reference == "03/2099" }
        assertEquals(MarcheStatut.ACHEVE, updated03.statut(ref))
        assertEquals(0, updated03.retardJours(ref))
        assertEquals(3, list.count { it.statut(ref) == MarcheStatut.ACHEVE })
        assertEquals(1, list.count { it.statut(ref) == MarcheStatut.EN_RETARD })

        // 6. Changer une pièce de checklist met à jour x/8
        val beforeReceived = updated03.checklistReceivedCount
        val firstMissing = updated03.sortedChecklist.first { it.statusEnum == ChecklistStatus.MANQUANTE }
        repository.updateChecklistStatus(firstMissing.id, ChecklistStatus.RECUE)
        list = repository.allMarches.first()
        val afterReceived = list.first { it.marche.reference == "03/2099" }.checklistReceivedCount
        assertEquals(beforeReceived + 1, afterReceived)

        // 5. Créer puis supprimer un marché
        val newId = repository.createMarche(
            MarcheEntity(
                reference = "07/2099",
                commune = "Nouveauville",
                entreprise = "STE TEST SARL",
                objet = "Test création",
                montantDh = 300_000L,
                dateOsIso = "2099-02-01",
                delaiMois = 5,
                avancementPct = 10
            )
        )
        list = repository.allMarches.first()
        assertEquals(7, list.size)
        val created = list.first { it.marche.id == newId }
        assertEquals("01/07/2099", created.expirationDateFr)
        assertEquals(8, created.checklistItems.size)

        repository.deleteMarche(newId)
        assertEquals(6, repository.allMarches.first().size)

        // 7. Vérification des totaux du rapport & export texte
        val activeList = list.filter { it.marche.id != newId }
        val summary = ReportExporter.computeSummary(activeList, ref)
        assertEquals(6, summary.totalCount)
        assertEquals(6_650_000L, summary.totalBudgetDh)
        assertEquals(3, summary.completedCount)
        assertEquals(1, summary.overdueCount)

        val textReport = ReportExporter.buildPlainTextReport(
            activeList,
            ref,
            "Organisation Démo",
            "Service Démo"
        )
        assertTrue(textReport.contains("TOTAUX VÉRIFIÉS"))
        assertTrue(textReport.contains("01/2099"))
        assertTrue(textReport.contains("03/2099"))

        // 8. Réinitialiser la démo restaure exactement les 6 marchés initiaux
        repository.resetDemo()
        val resetList = repository.allMarches.first()
        assertEquals(6, resetList.size)
        assertEquals(2, resetList.count { it.statut(ref) == MarcheStatut.ACHEVE })
        assertEquals(2, resetList.count { it.statut(ref) == MarcheStatut.EN_RETARD })
        assertEquals(65, resetList.first { it.marche.reference == "03/2099" }.marche.avancementPct)
    }

    @Test
    fun `app name matches french requirement`() {
        assertEquals("Suivi Marchés Démo", context.getString(R.string.app_name))
    }
}
