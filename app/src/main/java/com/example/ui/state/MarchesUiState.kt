package com.example.ui.state

import com.example.data.local.AppPreferences
import com.example.data.model.ChecklistStatus
import com.example.data.model.MarcheWithChecklist
import com.example.util.DemoDate

enum class AppTab {
    DASHBOARD,
    MARCHES,
    RAPPORT,
    PARAMETRES
}

enum class MarcheFilter(val labelFr: String) {
    TOUS("Tous"),
    EN_COURS("En cours"),
    ACHEVES("Achevés"),
    EN_RETARD("En retard")
}

data class DashboardKpis(
    val totalCount: Int = 0,
    val averageProgressPct: Int = 0,
    val completedCount: Int = 0,
    val overdueCount: Int = 0,
    val inProgressCount: Int = 0,
    val totalBudgetDh: Long = 0L,
    val completedBudgetDh: Long = 0L,
    val overdueBudgetDh: Long = 0L,
    val totalChecklistReceived: Int = 0,
    val totalChecklistExpected: Int = 0
)

sealed interface EditorTarget {
    data object None : EditorTarget
    data object NewMarche : EditorTarget
    data class EditMarche(val marcheId: Long) : EditorTarget
}

data class MainUiState(
    val isLoading: Boolean = true,
    val allMarches: List<MarcheWithChecklist> = emptyList(),
    val filteredMarches: List<MarcheWithChecklist> = emptyList(),
    val overdueMarches: List<MarcheWithChecklist> = emptyList(),
    val kpis: DashboardKpis = DashboardKpis(),
    val preferences: AppPreferences = AppPreferences(),
    val searchQuery: String = "",
    val selectedFilter: MarcheFilter = MarcheFilter.TOUS,
    val currentTab: AppTab = AppTab.DASHBOARD,
    val editorTarget: EditorTarget = EditorTarget.None
) {
    val referenceDate: DemoDate
        get() = preferences.referenceDate

    val editingMarche: MarcheWithChecklist?
        get() = when (val target = editorTarget) {
            is EditorTarget.EditMarche -> allMarches.firstOrNull { it.marche.id == target.marcheId }
            else -> null
        }
}

data class DraftChecklistItem(
    val ordre: Int,
    val libelle: String,
    val status: ChecklistStatus
)
