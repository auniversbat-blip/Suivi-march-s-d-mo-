package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MarcheDetailScreen
import com.example.ui.screens.MarchesListScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.state.AppTab
import com.example.ui.state.EditorTarget
import com.example.ui.state.MarchesViewModel
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val shortLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val Destinations = listOf(
    NavDestination(
        tab = AppTab.DASHBOARD,
        label = "Tableau de bord",
        shortLabel = "Tableau",
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_tab_dashboard"
    ),
    NavDestination(
        tab = AppTab.MARCHES,
        label = "Marchés",
        shortLabel = "Marchés",
        selectedIcon = Icons.Rounded.Assignment,
        unselectedIcon = Icons.Outlined.Assignment,
        testTag = "nav_tab_marches"
    ),
    NavDestination(
        tab = AppTab.RAPPORT,
        label = "Rapport",
        shortLabel = "Rapport",
        selectedIcon = Icons.Rounded.Assessment,
        unselectedIcon = Icons.Outlined.Assessment,
        testTag = "nav_tab_rapport"
    ),
    NavDestination(
        tab = AppTab.PARAMETRES,
        label = "Paramètres",
        shortLabel = "Paramètres",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_parametres"
    )
)

@Composable
fun SuiviMarchesApp(viewModel: MarchesViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val isEditorOpen = uiState.editorTarget != EditorTarget.None

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                )
            },
            bottomBar = {
                if (!useRail && !isEditorOpen) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        Destinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.shortLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = NavyContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isEditorOpen) {
                    NavigationRail(
                        containerColor = Color.White,
                        contentColor = NavyPrimary
                    ) {
                        Destinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.shortLabel,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = NavyContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when {
                        uiState.isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CyanSecondary)
                            }
                        }

                        isEditorOpen -> {
                            MarcheDetailScreen(
                                existing = uiState.editingMarche,
                                referenceDate = uiState.referenceDate,
                                onBack = viewModel::closeEditor,
                                onSave = { existingId, ref, commune, entreprise, objet, montant, dateOsIso, delai, avancement, newChecklist ->
                                    viewModel.saveMarche(
                                        existingId = existingId,
                                        reference = ref,
                                        commune = commune,
                                        entreprise = entreprise,
                                        objet = objet,
                                        montantDh = montant,
                                        dateOsIso = dateOsIso,
                                        delaiMois = delai,
                                        avancementPct = avancement,
                                        newChecklistStatuses = newChecklist
                                    )
                                },
                                onDelete = viewModel::deleteMarche,
                                onUpdateChecklistItem = viewModel::updateChecklistItem,
                                onOpenNewMarche = viewModel::openNewMarche
                            )
                        }

                        else -> {
                            when (uiState.currentTab) {
                                AppTab.DASHBOARD -> DashboardScreen(
                                    uiState = uiState,
                                    onOpenFilter = viewModel::openFilterFromDashboard,
                                    onOpenMarche = viewModel::openMarcheDetail,
                                    onOpenNewMarche = viewModel::openNewMarche,
                                    onOpenReport = { viewModel.selectTab(AppTab.RAPPORT) }
                                )

                                AppTab.MARCHES -> MarchesListScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::onSearchQueryChange,
                                    onFilterChange = viewModel::onFilterChange,
                                    onOpenMarche = viewModel::openMarcheDetail,
                                    onOpenNewMarche = viewModel::openNewMarche
                                )

                                AppTab.RAPPORT -> ReportScreen(
                                    uiState = uiState,
                                    onShowMessage = { msg ->
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(msg)
                                        }
                                    }
                                )

                                AppTab.PARAMETRES -> SettingsScreen(
                                    uiState = uiState,
                                    onUpdateReferenceDate = viewModel::updateReferenceDate,
                                    onUpdateReportHeaders = viewModel::updateReportHeaders,
                                    onResetDemo = viewModel::resetDemo
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
