package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChecklistStatus
import com.example.data.model.DemoSeedData
import com.example.data.model.MarcheStatut
import com.example.data.model.MarcheWithChecklist
import com.example.ui.components.AnimatedProgressTrack
import com.example.ui.components.ChecklistMiniPill
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusNeutral
import com.example.ui.theme.StatusNeutralBg
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DateUtils
import com.example.util.DemoDate
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarcheDetailScreen(
    existing: MarcheWithChecklist?,
    referenceDate: DemoDate,
    onBack: () -> Unit,
    onSave: (
        existingId: Long?,
        reference: String,
        commune: String,
        entreprise: String,
        objet: String,
        montantDh: Long,
        dateOsIso: String,
        delaiMois: Int,
        avancementPct: Int,
        newChecklistStatuses: List<ChecklistStatus>?
    ) -> Unit,
    onDelete: (Long) -> Unit,
    onUpdateChecklistItem: (Long, ChecklistStatus) -> Unit,
    onOpenNewMarche: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isNew = existing == null
    val sessionKey = existing?.marche?.id ?: -1L

    var reference by remember(sessionKey) { mutableStateOf(existing?.marche?.reference ?: "") }
    var commune by remember(sessionKey) { mutableStateOf(existing?.marche?.commune ?: "") }
    var entreprise by remember(sessionKey) { mutableStateOf(existing?.marche?.entreprise ?: "") }
    var objet by remember(sessionKey) { mutableStateOf(existing?.marche?.objet ?: "") }
    var montantText by remember(sessionKey) {
        mutableStateOf(existing?.marche?.montantDh?.toString() ?: "")
    }
    var dateOsText by remember(sessionKey) {
        mutableStateOf(existing?.dateOsFr?.takeIf { it != "—" } ?: referenceDate.toFr())
    }
    var delaiText by remember(sessionKey) {
        mutableStateOf(existing?.marche?.delaiMois?.toString() ?: "6")
    }
    var avancementText by remember(sessionKey) {
        mutableStateOf((existing?.marche?.avancementPct ?: 0).toString())
    }
    var errorText by remember(sessionKey) { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Draft checklist uniquement pour un nouveau marché non encore enregistré
    val draftChecklist = remember(sessionKey) {
        mutableStateListOf<ChecklistStatus>().apply {
            repeat(DemoSeedData.CHECKLIST_LABELS.size) { add(ChecklistStatus.MANQUANTE) }
        }
    }

    LaunchedEffect(existing?.marche?.id) {
        if (existing != null) {
            reference = existing.marche.reference
            commune = existing.marche.commune
            entreprise = existing.marche.entreprise
            objet = existing.marche.objet
            montantText = existing.marche.montantDh.toString()
            dateOsText = existing.dateOsFr.takeIf { it != "—" } ?: referenceDate.toFr()
            delaiText = existing.marche.delaiMois.toString()
            avancementText = existing.marche.avancementPct.toString()
        }
    }

    val parsedOs = DateUtils.parseFr(dateOsText)
    val parsedDelai = delaiText.toIntOrNull()?.coerceAtLeast(0)
    val computedExpDate: DemoDate? = if (parsedOs != null && parsedDelai != null) {
        parsedOs.plusMonths(parsedDelai)
    } else null
    val parsedAvancement = avancementText.toIntOrNull()?.coerceIn(0, 100) ?: 0
    val liveRetardJours = if (parsedOs != null && parsedDelai != null) {
        DateUtils.computeRetardJours(parsedOs.toIso(), parsedDelai, parsedAvancement, referenceDate)
    } else 0
    val liveStatut = when {
        parsedAvancement >= 100 -> MarcheStatut.ACHEVE
        liveRetardJours > 0 -> MarcheStatut.EN_RETARD
        else -> MarcheStatut.EN_COURS
    }

    val checklistReceivedCount = if (existing != null) {
        existing.checklistReceivedCount
    } else {
        draftChecklist.count { it == ChecklistStatus.RECUE }
    }
    val checklistMissingCount = if (existing != null) {
        existing.checklistMissingCount
    } else {
        draftChecklist.count { it == ChecklistStatus.MANQUANTE }
    }
    val checklistNaCount = if (existing != null) {
        existing.checklistNaCount
    } else {
        draftChecklist.count { it == ChecklistStatus.NA }
    }

    fun submitSave() {
        val os = DateUtils.parseFr(dateOsText)
        val montant = montantText.replace(" ", "").replace("\u00A0", "").toLongOrNull()
        val delai = delaiText.toIntOrNull()
        val avancement = avancementText.toIntOrNull()

        when {
            reference.isBlank() || commune.isBlank() || entreprise.isBlank() || objet.isBlank() -> {
                errorText = "Veuillez renseigner la référence, la commune, l'entreprise et l'objet."
            }
            montant == null || montant < 0L -> {
                errorText = "Montant invalide (entrez un nombre entier en DH)."
            }
            os == null -> {
                errorText = "Format de date OS invalide (attendu : JJ/MM/AAAA)."
            }
            delai == null || delai < 1 -> {
                errorText = "Le délai doit être un nombre entier d'au moins 1 mois."
            }
            avancement == null || avancement !in 0..100 -> {
                errorText = "L'avancement doit être compris entre 0 et 100 %."
            }
            else -> {
                errorText = null
                onSave(
                    existing?.marche?.id,
                    reference,
                    commune,
                    entreprise,
                    objet,
                    montant,
                    os.toIso(),
                    delai,
                    avancement,
                    if (isNew) draftChecklist.toList() else null
                )
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = (parsedOs ?: referenceDate).toUtcMillis()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            dateOsText = DateUtils.fromUtcMillis(millis).toFr()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Valider", color = NavyPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showDeleteDialog && existing != null) {
        ConfirmActionDialog(
            title = "Supprimer ce marché ?",
            message = "Le marché ${existing.marche.reference} et sa checklist de 8 pièces seront définitivement supprimés de l'appareil.",
            confirmLabel = "Supprimer",
            onConfirm = {
                showDeleteDialog = false
                onDelete(existing.marche.id)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("marche_detail_screen")
    ) {
        // Barre supérieure
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NavyPrimary,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Retour",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = if (isNew) "Nouveau marché" else "Fiche ${existing?.marche?.reference.orEmpty()}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Date de réf. : ${referenceDate.toFr()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
                StatusBadge(
                    statut = liveStatut,
                    retardJours = liveRetardJours,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Message d'erreur de validation
            if (errorText != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = StatusRedBg),
                        border = BorderStroke(1.dp, StatusRed.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = errorText.orEmpty(),
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Section 1 : Informations générales
            item {
                SectionCard(title = "Informations générales") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FormField(
                            value = reference,
                            onValueChange = { reference = it },
                            label = "Référence *",
                            placeholder = "ex. 07/2099",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_reference")
                        )
                        FormField(
                            value = montantText,
                            onValueChange = { montantText = it.filter { ch -> ch.isDigit() } },
                            label = "Montant (DH) *",
                            placeholder = "1000000",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("input_montant")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FormField(
                        value = commune,
                        onValueChange = { commune = it },
                        label = "Commune *",
                        placeholder = "ex. Exempleville",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_commune")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FormField(
                        value = entreprise,
                        onValueChange = { entreprise = it },
                        label = "Entreprise *",
                        placeholder = "ex. STE DEMO SARL",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_entreprise")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FormField(
                        value = objet,
                        onValueChange = { objet = it },
                        label = "Objet du marché *",
                        placeholder = "ex. Aménagement piste démo",
                        singleLine = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_objet")
                    )
                }
            }

            // Section 2 : Délais et avancement
            item {
                SectionCard(title = "Délais et avancement") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        OutlinedTextField(
                            value = dateOsText,
                            onValueChange = { dateOsText = it },
                            label = { Text("Date OS *") },
                            placeholder = { Text("01/01/2099") },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showDatePicker = true },
                                    modifier = Modifier.testTag("pick_date_os_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = "Choisir la date OS",
                                        tint = CyanSecondary
                                    )
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = outlinedColors(),
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("input_date_os")
                        )
                        FormField(
                            value = delaiText,
                            onValueChange = { delaiText = it.filter { ch -> ch.isDigit() } },
                            label = "Délai (mois) *",
                            placeholder = "6",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("input_delai_mois")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Date d'expiration calculée automatiquement
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("computed_expiration_box"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (liveStatut == MarcheStatut.EN_RETARD) StatusRedBg else CyanSoft,
                        border = BorderStroke(
                            1.dp,
                            if (liveStatut == MarcheStatut.EN_RETARD) StatusRed.copy(alpha = 0.25f)
                            else CyanSecondary.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventAvailable,
                                    contentDescription = null,
                                    tint = if (liveStatut == MarcheStatut.EN_RETARD) StatusRed else CyanSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Date d'expiration (auto : OS + délai)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = computedExpDate?.toFr() ?: "Date ou délai invalide",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (liveStatut == MarcheStatut.EN_RETARD) StatusRed else NavyPrimary
                                    )
                                }
                            }
                            if (liveStatut == MarcheStatut.EN_RETARD) {
                                Text(
                                    text = "+$liveRetardJours j",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StatusRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Avancement : curseur + saisie numérique
                    val progressBarColor = when (liveStatut) {
                        MarcheStatut.ACHEVE -> StatusGreen
                        MarcheStatut.EN_RETARD -> StatusRed
                        MarcheStatut.EN_COURS -> CyanSecondary
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Avancement physique",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = if (parsedAvancement >= 100) "Statut automatique : Achevé"
                                else "Curseur ou saisie directe (0–100 %)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (parsedAvancement >= 100) StatusGreen else TextMuted
                            )
                        }
                        OutlinedTextField(
                            value = avancementText,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(3)
                                val num = digits.toIntOrNull()
                                avancementText = when {
                                    digits.isEmpty() -> ""
                                    num != null && num > 100 -> "100"
                                    else -> digits
                                }
                            },
                            suffix = { Text("%") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = outlinedColors(),
                            modifier = Modifier
                                .width(92.dp)
                                .testTag("input_avancement")
                        )
                    }

                    Slider(
                        value = parsedAvancement.toFloat(),
                        onValueChange = { avancementText = it.roundToInt().toString() },
                        valueRange = 0f..100f,
                        steps = 19,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("slider_avancement"),
                        colors = SliderDefaults.colors(
                            thumbColor = progressBarColor,
                            activeTrackColor = progressBarColor,
                            inactiveTrackColor = Color(0xFFE0E8F1)
                        )
                    )
                    AnimatedProgressTrack(progressPct = parsedAvancement, color = progressBarColor)
                }
            }

            // Section 3 : Boutons d'action fiche
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { submitSave() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_market_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enregistrer", style = MaterialTheme.typography.titleSmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenNewMarche,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_new_market_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OrangeTertiary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangeTertiary)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nouveau marché", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }

                        if (!isNew) {
                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("delete_market_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, StatusRed.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Supprimer", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Section 4 : Checklist dossier (8 pièces)
            item {
                SectionCard(
                    title = "Checklist du dossier",
                    trailing = {
                        ChecklistMiniPill(
                            received = checklistReceivedCount,
                            total = DemoSeedData.CHECKLIST_LABELS.size,
                            modifier = Modifier.testTag("detail_checklist_progress_pill")
                        )
                    }
                ) {
                    Text(
                        text = "$checklistReceivedCount/8 reçues • $checklistMissingCount manquante(s) • $checklistNaCount N/A",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AnimatedProgressTrack(
                        progressPct = Math.round((checklistReceivedCount / 8.0) * 100).toInt(),
                        color = if (checklistReceivedCount == 8) StatusGreen else NavyPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val displayItems = existing?.sortedChecklist
                    DemoSeedData.CHECKLIST_LABELS.forEachIndexed { idx, defaultLabel ->
                        val itemEntity = displayItems?.getOrNull(idx)
                        val label = itemEntity?.libelle ?: defaultLabel
                        val currentStatus = itemEntity?.statusEnum ?: draftChecklist.getOrElse(idx) {
                            ChecklistStatus.MANQUANTE
                        }

                        ChecklistRow(
                            order = idx + 1,
                            label = label,
                            status = currentStatus,
                            onSelectStatus = { newStatus ->
                                if (itemEntity != null) {
                                    onUpdateChecklistItem(itemEntity.id, newStatus)
                                } else {
                                    draftChecklist[idx] = newStatus
                                }
                            }
                        )
                        if (idx < DemoSeedData.CHECKLIST_LABELS.lastIndex) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
                trailing?.invoke()
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ChecklistRow(
    order: Int,
    label: String,
    status: ChecklistStatus,
    onSelectStatus: (ChecklistStatus) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (status == ChecklistStatus.RECUE) StatusGreenBg else NavySoft
                ) {
                    Text(
                        text = "$order",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (status == ChecklistStatus.RECUE) StatusGreen else NavyPrimary
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (status == ChecklistStatus.RECUE) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Pièce reçue",
                        tint = StatusGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChecklistStatus.entries.forEach { option ->
                    val selected = status == option
                    val (bg, fg, border) = when {
                        selected && option == ChecklistStatus.RECUE -> Triple(StatusGreen, Color.White, StatusGreen)
                        selected && option == ChecklistStatus.MANQUANTE -> Triple(StatusRed, Color.White, StatusRed)
                        selected && option == ChecklistStatus.NA -> Triple(StatusNeutral, Color.White, StatusNeutral)
                        else -> Triple(Color.White, TextSecondary, MaterialTheme.colorScheme.outline)
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("checklist_${order}_${option.storageValue.lowercase()}")
                            .clickable { onSelectStatus(option) },
                        shape = RoundedCornerShape(10.dp),
                        color = bg,
                        border = BorderStroke(1.dp, border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = option.labelFr,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = TextMuted) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = outlinedColors(),
        modifier = modifier
    )
}

@Composable
private fun outlinedColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CyanSecondary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = CyanSecondary,
    unfocusedLabelColor = TextSecondary,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
