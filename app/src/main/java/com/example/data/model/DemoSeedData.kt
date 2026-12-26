package com.example.data.model

object DemoSeedData {
    val CHECKLIST_LABELS: List<String> = listOf(
        "CPS",
        "Ordre de service",
        "Attachement final",
        "PV de réception",
        "Photos",
        "Plan de situation",
        "Bénéficiaires",
        "Rapport final"
    )

    data class SeedEntry(
        val marche: MarcheEntity,
        val statuses: List<ChecklistStatus>
    )

    fun entries(): List<SeedEntry> = listOf(
        SeedEntry(
            marche = MarcheEntity(
                reference = "01/2099",
                commune = "Exempleville",
                entreprise = "STE DEMO SARL",
                objet = "Aménagement piste démo",
                montantDh = 1_000_000L,
                dateOsIso = "2099-01-01",
                delaiMois = 8,
                avancementPct = 40,
                updatedAt = 1_001L
            ),
            statuses = listOf(
                ChecklistStatus.RECUE,     // CPS
                ChecklistStatus.RECUE,     // Ordre de service
                ChecklistStatus.MANQUANTE, // Attachement final
                ChecklistStatus.MANQUANTE, // PV de réception
                ChecklistStatus.RECUE,     // Photos
                ChecklistStatus.RECUE,     // Plan de situation
                ChecklistStatus.MANQUANTE, // Bénéficiaires
                ChecklistStatus.MANQUANTE  // Rapport final
            )
        ),
        SeedEntry(
            marche = MarcheEntity(
                reference = "02/2099",
                commune = "Testbourg",
                entreprise = "STE EXEMPLE SARL",
                objet = "Point d'eau démo",
                montantDh = 2_000_000L,
                dateOsIso = "2099-01-01",
                delaiMois = 6,
                avancementPct = 100,
                updatedAt = 1_002L
            ),
            statuses = List(8) { ChecklistStatus.RECUE }
        ),
        SeedEntry(
            marche = MarcheEntity(
                reference = "03/2099",
                commune = "Démonville",
                entreprise = "STE FICTIVE SARL",
                objet = "Ouvrage démo",
                montantDh = 750_000L,
                dateOsIso = "2098-06-01",
                delaiMois = 6,
                avancementPct = 65,
                updatedAt = 1_003L
            ),
            statuses = listOf(
                ChecklistStatus.RECUE,     // CPS
                ChecklistStatus.RECUE,     // Ordre de service
                ChecklistStatus.MANQUANTE, // Attachement final
                ChecklistStatus.MANQUANTE, // PV de réception
                ChecklistStatus.RECUE,     // Photos
                ChecklistStatus.RECUE,     // Plan de situation
                ChecklistStatus.NA,        // Bénéficiaires
                ChecklistStatus.MANQUANTE  // Rapport final
            )
        ),
        SeedEntry(
            marche = MarcheEntity(
                reference = "04/2099",
                commune = "Modèlebourg",
                entreprise = "STE TEST SARL",
                objet = "Réhabilitation démo",
                montantDh = 1_500_000L,
                dateOsIso = "2099-03-01",
                delaiMois = 10,
                avancementPct = 85,
                updatedAt = 1_004L
            ),
            statuses = listOf(
                ChecklistStatus.RECUE,     // CPS
                ChecklistStatus.RECUE,     // Ordre de service
                ChecklistStatus.RECUE,     // Attachement final
                ChecklistStatus.MANQUANTE, // PV de réception
                ChecklistStatus.RECUE,     // Photos
                ChecklistStatus.RECUE,     // Plan de situation
                ChecklistStatus.RECUE,     // Bénéficiaires
                ChecklistStatus.MANQUANTE  // Rapport final
            )
        ),
        SeedEntry(
            marche = MarcheEntity(
                reference = "05/2099",
                commune = "Exempleville",
                entreprise = "STE DEMO SARL",
                objet = "Citerne démo",
                montantDh = 500_000L,
                dateOsIso = "2099-01-01",
                delaiMois = 4,
                avancementPct = 100,
                updatedAt = 1_005L
            ),
            statuses = listOf(
                ChecklistStatus.RECUE, // CPS
                ChecklistStatus.RECUE, // Ordre de service
                ChecklistStatus.RECUE, // Attachement final
                ChecklistStatus.RECUE, // PV de réception
                ChecklistStatus.RECUE, // Photos
                ChecklistStatus.RECUE, // Plan de situation
                ChecklistStatus.NA,    // Bénéficiaires
                ChecklistStatus.RECUE  // Rapport final
            )
        ),
        SeedEntry(
            marche = MarcheEntity(
                reference = "06/2099",
                commune = "Testbourg",
                entreprise = "STE EXEMPLE SARL",
                objet = "Piste démo 2",
                montantDh = 900_000L,
                dateOsIso = "2098-09-01",
                delaiMois = 9,
                avancementPct = 25,
                updatedAt = 1_006L
            ),
            statuses = listOf(
                ChecklistStatus.RECUE,     // CPS
                ChecklistStatus.RECUE,     // Ordre de service
                ChecklistStatus.MANQUANTE, // Attachement final
                ChecklistStatus.MANQUANTE, // PV de réception
                ChecklistStatus.MANQUANTE, // Photos
                ChecklistStatus.RECUE,     // Plan de situation
                ChecklistStatus.MANQUANTE, // Bénéficiaires
                ChecklistStatus.MANQUANTE  // Rapport final
            )
        )
    )

    fun defaultChecklistFor(marcheId: Long): List<ChecklistItemEntity> {
        return CHECKLIST_LABELS.mapIndexed { index, label ->
            ChecklistItemEntity(
                marcheId = marcheId,
                ordre = index + 1,
                libelle = label,
                statut = ChecklistStatus.MANQUANTE.storageValue
            )
        }
    }
}
