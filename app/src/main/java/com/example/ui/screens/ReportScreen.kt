package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.MarcheStatut
import com.example.ui.components.DemoPillBadge
import com.example.ui.state.MainUiState
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FormatUtils
import com.example.util.ReportExporter

@Composable
fun ReportScreen(
    uiState: MainUiState,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val summary = ReportExporter.computeSummary(uiState.allMarches, uiState.referenceDate)
    val prefs = uiState.preferences

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("report_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // En-tête bleu marine cohérent avec la barre de statut
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyPrimary)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
            ) {
                Text(
                    text = "Rapport hebdomadaire",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Aperçu prêt à partager ou imprimer · ${uiState.referenceDate.toFr()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(OrangeTertiary)
        )

        // Boutons d'action Partager / Imprimer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val ok = ReportExporter.sharePdfReport(
                                    context = context,
                                    marches = uiState.allMarches,
                                    referenceDate = uiState.referenceDate,
                                    organizationLabel = prefs.organizationLabel,
                                    authorLabel = prefs.authorLabel
                                )
                                if (!ok) {
                                    onShowMessage("Impossible de générer le PDF.")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("report_share_pdf_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("PDF", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                ReportExporter.shareTextReport(
                                    context = context,
                                    marches = uiState.allMarches,
                                    referenceDate = uiState.referenceDate,
                                    organizationLabel = prefs.organizationLabel,
                                    authorLabel = prefs.authorLabel
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("report_share_text_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyanSecondary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanSecondary),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Texte", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                ReportExporter.printReport(
                                    context = context,
                                    marches = uiState.allMarches,
                                    referenceDate = uiState.referenceDate,
                                    organizationLabel = prefs.organizationLabel,
                                    authorLabel = prefs.authorLabel
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("report_print_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeTertiary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Imprimer", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Document rapport format papier blanc
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // En-tête document bleu marine + liseré orange
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NavyPrimary)
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RAPPORT HEBDOMADAIRE",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                DemoPillBadge(label = "FICTIF")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = prefs.organizationLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${prefs.authorLabel}  •  Date de réf. : ${uiState.referenceDate.toFr()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(OrangeTertiary)
                        )

                        Column(modifier = Modifier.padding(16.dp)) {
                            // KPI synthèse
                            Text(
                                text = "Synthèse des indicateurs",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReportKpiMini("Marchés", "${summary.totalCount}", NavyPrimary, NavySoft, Modifier.weight(1f))
                                ReportKpiMini("Moy.", FormatUtils.formatPercent(summary.averageProgressPct), CyanSecondary, CyanSoft, Modifier.weight(1f))
                                ReportKpiMini("Achevés", "${summary.completedCount}", StatusGreen, StatusGreenBg, Modifier.weight(1f))
                                ReportKpiMini("Retard", "${summary.overdueCount}", StatusRed, StatusRedBg, Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Tableau scrollable horizontalement sur petit écran
                            Text(
                                text = "Tableau détaillé des marchés",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                // En-tête du tableau
                                Row(
                                    modifier = Modifier
                                        .background(CyanSecondary, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableCellHeader("Réf.", 74)
                                    TableCellHeader("Commune", 104)
                                    TableCellHeader("Entreprise", 122)
                                    TableCellHeader("Montant (DH)", 108, TextAlign.End)
                                    TableCellHeader("Expiration", 88, TextAlign.Center)
                                    TableCellHeader("Avanc.", 62, TextAlign.End)
                                    TableCellHeader("Dossier", 60, TextAlign.Center)
                                    TableCellHeader("Statut", 96, TextAlign.Center)
                                }

                                uiState.allMarches.forEachIndexed { idx, item ->
                                    val m = item.marche
                                    val statut = item.statut(uiState.referenceDate)
                                    val retard = item.retardJours(uiState.referenceDate)
                                    val rowBg = if (idx % 2 == 0) Color.White else Color(0xFFF6F9FC)
                                    val statusText = when (statut) {
                                        MarcheStatut.ACHEVE -> "Achevé"
                                        MarcheStatut.EN_RETARD -> "Retard $retard j"
                                        MarcheStatut.EN_COURS -> "En cours"
                                    }
                                    val statusColor = when (statut) {
                                        MarcheStatut.ACHEVE -> StatusGreen
                                        MarcheStatut.EN_RETARD -> StatusRed
                                        MarcheStatut.EN_COURS -> CyanSecondary
                                    }

                                    Row(
                                        modifier = Modifier
                                            .background(rowBg)
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TableCellBody(m.reference, 74, bold = true, color = NavyPrimary)
                                        TableCellBody(m.commune, 104)
                                        TableCellBody(m.entreprise, 122)
                                        TableCellBody(
                                            FormatUtils.formatNumber(m.montantDh),
                                            108,
                                            align = TextAlign.End
                                        )
                                        TableCellBody(item.expirationDateFr, 88, align = TextAlign.Center)
                                        TableCellBody(
                                            FormatUtils.formatPercent(m.avancementPct),
                                            62,
                                            bold = true,
                                            align = TextAlign.End
                                        )
                                        TableCellBody(
                                            "${item.checklistReceivedCount}/8",
                                            60,
                                            align = TextAlign.Center
                                        )
                                        TableCellBody(
                                            statusText,
                                            96,
                                            bold = true,
                                            color = statusColor,
                                            align = TextAlign.Center
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Totaux vérifiés
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("report_totals_card"),
                                shape = RoundedCornerShape(12.dp),
                                color = NavySoft,
                                border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.25f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Totaux vérifiés",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NavyPrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    TotalLine("Nombre total de marchés", "${summary.totalCount}")
                                    TotalLine(
                                        "Répartition",
                                        "${summary.completedCount} achevé(s) • ${summary.inProgressCount} en cours • ${summary.overdueCount} en retard"
                                    )
                                    TotalLine("Budget cumulé", FormatUtils.formatMontantDh(summary.totalBudgetDh), highlight = true)
                                    TotalLine("Avancement moyen", FormatUtils.formatPercent(summary.averageProgressPct))
                                    TotalLine("Complétude dossiers", "${summary.totalChecklistReceived}/${summary.totalChecklistExpected} pièces reçues")
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Document de démonstration généré localement — aucune donnée réelle.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ReportKpiMini(
    label: String,
    value: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TableCellHeader(
    text: String,
    widthDp: Int,
    align: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = Modifier
            .width(widthDp.dp)
            .padding(horizontal = 4.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = align,
        maxLines = 1
    )
}

@Composable
private fun TableCellBody(
    text: String,
    widthDp: Int,
    bold: Boolean = false,
    color: Color = TextPrimary,
    align: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = Modifier
            .width(widthDp.dp)
            .padding(horizontal = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        textAlign = align,
        maxLines = 1
    )
}

@Composable
private fun TotalLine(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = if (highlight) NavyPrimary else TextPrimary
        )
    }
}
