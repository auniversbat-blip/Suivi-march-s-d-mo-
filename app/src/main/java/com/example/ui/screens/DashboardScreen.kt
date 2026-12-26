package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MarcheWithChecklist
import com.example.ui.components.BlueprintHeroBanner
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.KpiCard
import com.example.ui.components.MarcheCard
import com.example.ui.state.DashboardKpis
import com.example.ui.state.MainUiState
import com.example.ui.state.MarcheFilter
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OrangeSoft
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FormatUtils

@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onOpenFilter: (MarcheFilter) -> Unit,
    onOpenMarche: (Long) -> Unit,
    onOpenNewMarche: () -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val kpis = uiState.kpis

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            BlueprintHeroBanner {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DemoPillBadge(label = "DÉMO FICTIVE")
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = Color(0xFFFFE1C4),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Réf. ${uiState.referenceDate.toFr()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Suivi Marchés Démo",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tableau de bord consolidé · Données fictives locales",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }
        }

        // 4 Cartes KPI principales
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "Marchés suivis",
                        value = "${kpis.totalCount}",
                        subtitle = "${kpis.inProgressCount} en cours",
                        accentColor = NavyPrimary,
                        iconBgColor = NavySoft,
                        icon = Icons.Rounded.Assignment,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_total_markets",
                        onClick = { onOpenFilter(MarcheFilter.TOUS) }
                    )
                    KpiCard(
                        title = "Avancement moy.",
                        value = FormatUtils.formatPercent(kpis.averageProgressPct),
                        subtitle = "Moyenne globale",
                        accentColor = CyanSecondary,
                        iconBgColor = CyanSoft,
                        icon = Icons.Rounded.TrendingUp,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_avg_progress",
                        onClick = { onOpenFilter(MarcheFilter.EN_COURS) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "Marchés achevés",
                        value = "${kpis.completedCount}",
                        subtitle = "À 100 %",
                        accentColor = StatusGreen,
                        iconBgColor = StatusGreenBg,
                        icon = Icons.Rounded.CheckCircle,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_completed_markets",
                        onClick = { onOpenFilter(MarcheFilter.ACHEVES) }
                    )
                    KpiCard(
                        title = "En retard",
                        value = "${kpis.overdueCount}",
                        subtitle = if (kpis.overdueCount > 0) "Action requise" else "Tout est à jour",
                        accentColor = StatusRed,
                        iconBgColor = StatusRedBg,
                        icon = Icons.Rounded.WarningAmber,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_overdue_markets",
                        onClick = { onOpenFilter(MarcheFilter.EN_RETARD) }
                    )
                }

                // Carte synthèse budget + répartition visuelle
                BudgetAndDistributionCard(kpis = kpis)

                // Actions rapides
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenNewMarche,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dashboard_new_market_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrangeTertiary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nouveau", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onOpenReport,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dashboard_open_report_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assessment,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rapport", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Section des marchés en retard
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Marchés en retard",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                TextButton(
                    onClick = { onOpenFilter(MarcheFilter.TOUS) },
                    modifier = Modifier.testTag("dashboard_see_all_button")
                ) {
                    Text("Voir tous", color = CyanSecondary, style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = CyanSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (uiState.overdueMarches.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusGreenBg),
                    border = BorderStroke(1.dp, StatusGreen.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = StatusGreen,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = "Aucun retard constaté",
                                style = MaterialTheme.typography.titleMedium,
                                color = StatusGreen
                            )
                            Text(
                                text = "Tous les marchés sont dans les délais à la date du ${uiState.referenceDate.toFr()}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = uiState.overdueMarches,
                key = { "overdue_${it.marche.id}" }
            ) { item: MarcheWithChecklist ->
                MarcheCard(
                    item = item,
                    referenceDate = uiState.referenceDate,
                    onClick = { onOpenMarche(item.marche.id) },
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun BudgetAndDistributionCard(kpis: DashboardKpis) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(OrangeSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = OrangeTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Budget total engagé",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                        Text(
                            text = FormatUtils.formatMontantDh(kpis.totalBudgetDh),
                            style = MaterialTheme.typography.headlineSmall,
                            color = NavyPrimary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NavySoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Checklist,
                            contentDescription = null,
                            tint = NavyPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${kpis.totalChecklistReceived}/${kpis.totalChecklistExpected}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Barre segmentée par statut (Canvas)
            val total = kpis.totalCount.coerceAtLeast(1).toFloat()
            val completedFrac = kpis.completedCount / total
            val inProgressFrac = kpis.inProgressCount / total
            val overdueFrac = kpis.overdueCount / total

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFE5ECF3))
            ) {
                val w = size.width
                val h = size.height
                var startX = 0f
                if (completedFrac > 0f) {
                    val segW = w * completedFrac
                    drawRoundRect(
                        color = StatusGreen,
                        topLeft = Offset(startX, 0f),
                        size = Size(segW, h),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    startX += segW
                }
                if (inProgressFrac > 0f) {
                    val segW = w * inProgressFrac
                    drawRect(
                        color = CyanSecondary,
                        topLeft = Offset(startX, 0f),
                        size = Size(segW, h)
                    )
                    startX += segW
                }
                if (overdueFrac > 0f) {
                    val segW = (w - startX).coerceAtLeast(0f)
                    drawRoundRect(
                        color = StatusRed,
                        topLeft = Offset(startX, 0f),
                        size = Size(segW, h),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegendDot(color = StatusGreen, label = "Achevés : ${kpis.completedCount}")
                LegendDot(color = CyanSecondary, label = "En cours : ${kpis.inProgressCount}")
                LegendDot(color = StatusRed, label = "En retard : ${kpis.overdueCount}")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
