package com.example.data.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.util.DateUtils
import com.example.util.DemoDate

enum class MarcheStatut {
    EN_COURS,
    ACHEVE,
    EN_RETARD
}

data class MarcheWithChecklist(
    @Embedded val marche: MarcheEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "marcheId"
    )
    val checklistItems: List<ChecklistItemEntity>
) {
    val sortedChecklist: List<ChecklistItemEntity>
        get() = checklistItems.sortedBy { it.ordre }

    val dateOs: DemoDate?
        get() = DateUtils.parseIso(marche.dateOsIso)

    val dateOsFr: String
        get() = dateOs?.toFr() ?: "—"

    val expirationDate: DemoDate?
        get() = dateOs?.plusMonths(marche.delaiMois.coerceAtLeast(0))

    val expirationDateFr: String
        get() = expirationDate?.toFr() ?: "—"

    val checklistReceivedCount: Int
        get() = checklistItems.count { it.statusEnum == ChecklistStatus.RECUE }

    val checklistMissingCount: Int
        get() = checklistItems.count { it.statusEnum == ChecklistStatus.MANQUANTE }

    val checklistNaCount: Int
        get() = checklistItems.count { it.statusEnum == ChecklistStatus.NA }

    val checklistTotalCount: Int
        get() = checklistItems.size.takeIf { it > 0 } ?: DemoSeedData.CHECKLIST_LABELS.size

    fun retardJours(referenceDate: DemoDate): Int {
        return DateUtils.computeRetardJours(
            dateOsIso = marche.dateOsIso,
            delaiMois = marche.delaiMois,
            avancementPct = marche.avancementPct,
            referenceDate = referenceDate
        )
    }

    fun statut(referenceDate: DemoDate): MarcheStatut {
        return when {
            marche.avancementPct >= 100 -> MarcheStatut.ACHEVE
            retardJours(referenceDate) > 0 -> MarcheStatut.EN_RETARD
            else -> MarcheStatut.EN_COURS
        }
    }
}
