package com.example

import com.example.data.model.DemoSeedData
import com.example.data.model.MarcheStatut
import com.example.util.DateUtils
import com.example.util.DemoDate
import com.example.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `demo seed contains exactly 6 markets with expected KPIs`() {
        val ref = DemoDate.DEFAULT_DEMO_REF // 15/06/2099
        val entries = DemoSeedData.entries()
        assertEquals(6, entries.size)

        val completed = entries.count { it.marche.avancementPct >= 100 }
        val overdue = entries.count {
            DateUtils.computeRetardJours(
                it.marche.dateOsIso,
                it.marche.delaiMois,
                it.marche.avancementPct,
                ref
            ) > 0
        }
        val avg = Math.round(entries.map { it.marche.avancementPct }.average()).toInt()
        val totalBudget = entries.sumOf { it.marche.montantDh }

        assertEquals(2, completed)
        assertEquals(2, overdue)
        assertEquals(69, avg)
        assertEquals(6_650_000L, totalBudget)
    }

    @Test
    fun `expiration date and overdue days are exact`() {
        val ref = DemoDate(2099, 6, 15)

        // 03/2099: OS 01/06/2098 + 6 mois = 01/12/2098 -> 196 j de retard
        assertEquals("01/12/2098", DateUtils.computeExpirationFr("2098-06-01", 6))
        assertEquals(196, DateUtils.computeRetardJours("2098-06-01", 6, 65, ref))

        // 06/2099: OS 01/09/2098 + 9 mois = 01/06/2099 -> 14 j de retard
        assertEquals("01/06/2099", DateUtils.computeExpirationFr("2098-09-01", 9))
        assertEquals(14, DateUtils.computeRetardJours("2098-09-01", 9, 25, ref))

        // 01/2099: OS 01/01/2099 + 8 mois = 01/09/2099 -> 0 j
        assertEquals("01/09/2099", DateUtils.computeExpirationFr("2099-01-01", 8))
        assertEquals(0, DateUtils.computeRetardJours("2099-01-01", 8, 40, ref))

        // 04/2099: OS 01/03/2099 + 10 mois = 01/01/2100 -> 0 j
        assertEquals("01/01/2100", DateUtils.computeExpirationFr("2099-03-01", 10))
        assertEquals(0, DateUtils.computeRetardJours("2099-03-01", 10, 85, ref))

        // Un marché à 100 % n'est jamais en retard même si expiré
        assertEquals(0, DateUtils.computeRetardJours("2098-06-01", 6, 100, ref))
    }

    @Test
    fun `french date parsing and month clamping work safely`() {
        val parsed = DateUtils.parseFr("31/01/2099")
        assertNotNull(parsed)
        assertEquals("28/02/2099", parsed!!.plusMonths(1).toFr())
        assertTrue(FormatUtils.formatMontantDh(1_000_000L).contains("DH"))
        assertEquals(8, DemoSeedData.CHECKLIST_LABELS.size)
        assertEquals(MarcheStatut.ACHEVE.name, "ACHEVE")
    }
}
