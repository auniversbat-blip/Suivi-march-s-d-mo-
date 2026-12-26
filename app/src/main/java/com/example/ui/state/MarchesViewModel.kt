package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.model.ChecklistStatus
import com.example.data.model.MarcheEntity
import com.example.data.model.MarcheStatut
import com.example.data.model.MarcheWithChecklist
import com.example.data.repository.MarcheRepository
import com.example.util.DemoDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class MarchesViewModel(
    private val repository: MarcheRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(MarcheFilter.TOUS)
    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    private val _editorTarget = MutableStateFlow<EditorTarget>(EditorTarget.None)
    private val _isSeeded = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    private data class NavigationState(
        val searchQuery: String,
        val selectedFilter: MarcheFilter,
        val currentTab: AppTab,
        val editorTarget: EditorTarget,
        val isSeeded: Boolean
    )

    private val navFlow = combine(
        _searchQuery,
        _selectedFilter,
        _currentTab,
        _editorTarget,
        _isSeeded
    ) { query, filter, tab, target, seeded ->
        NavigationState(query, filter, tab, target, seeded)
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.allMarches,
        repository.preferences,
        navFlow
    ) { marches, prefs, nav ->
        val refDate = prefs.referenceDate
        val kpis = computeKpis(marches, refDate)
        val filtered = applySearchAndFilter(marches, nav.searchQuery, nav.selectedFilter, refDate)
        val overdue = marches
            .filter { it.statut(refDate) == MarcheStatut.EN_RETARD }
            .sortedByDescending { it.retardJours(refDate) }

        MainUiState(
            isLoading = !nav.isSeeded && marches.isEmpty(),
            allMarches = marches,
            filteredMarches = filtered,
            overdueMarches = overdue,
            kpis = kpis,
            preferences = prefs,
            searchQuery = nav.searchQuery,
            selectedFilter = nav.selectedFilter,
            currentTab = nav.currentTab,
            editorTarget = nav.editorTarget
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(isLoading = true)
    )

    fun selectTab(tab: AppTab) {
        _editorTarget.value = EditorTarget.None
        _currentTab.value = tab
    }

    fun openFilterFromDashboard(filter: MarcheFilter) {
        _selectedFilter.value = filter
        _searchQuery.value = ""
        _editorTarget.value = EditorTarget.None
        _currentTab.value = AppTab.MARCHES
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChange(filter: MarcheFilter) {
        _selectedFilter.value = filter
    }

    fun openMarcheDetail(marcheId: Long) {
        _editorTarget.value = EditorTarget.EditMarche(marcheId)
    }

    fun openNewMarche() {
        _editorTarget.value = EditorTarget.NewMarche
    }

    fun closeEditor() {
        _editorTarget.value = EditorTarget.None
    }

    fun saveMarche(
        existingId: Long?,
        reference: String,
        commune: String,
        entreprise: String,
        objet: String,
        montantDh: Long,
        dateOsIso: String,
        delaiMois: Int,
        avancementPct: Int,
        newChecklistStatuses: List<ChecklistStatus>? = null,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val cleanAvancement = avancementPct.coerceIn(0, 100)
            val cleanDelai = delaiMois.coerceAtLeast(1)
            val entity = MarcheEntity(
                id = existingId ?: 0L,
                reference = reference.trim(),
                commune = commune.trim(),
                entreprise = entreprise.trim(),
                objet = objet.trim(),
                montantDh = montantDh.coerceAtLeast(0L),
                dateOsIso = dateOsIso.trim(),
                delaiMois = cleanDelai,
                avancementPct = cleanAvancement
            )
            val savedId = if (existingId == null || existingId == 0L) {
                repository.createMarche(
                    marche = entity,
                    checklistStatuses = newChecklistStatuses ?: List(8) { ChecklistStatus.MANQUANTE }
                )
            } else {
                repository.updateMarche(entity)
                existingId
            }
            _events.emit("Marché enregistré avec succès.")
            _editorTarget.value = EditorTarget.EditMarche(savedId)
            onSaved(savedId)
        }
    }

    fun deleteMarche(marcheId: Long) {
        viewModelScope.launch {
            repository.deleteMarche(marcheId)
            _editorTarget.value = EditorTarget.None
            _events.emit("Marché supprimé.")
        }
    }

    fun updateChecklistItem(itemId: Long, status: ChecklistStatus) {
        viewModelScope.launch {
            repository.updateChecklistStatus(itemId, status)
        }
    }

    fun updateReferenceDate(date: DemoDate) {
        viewModelScope.launch {
            repository.updateReferenceDate(date)
            _events.emit("Date de référence mise à jour : ${date.toFr()}")
        }
    }

    fun updateReportHeaders(organization: String, author: String) {
        viewModelScope.launch {
            repository.updateReportHeaders(organization, author)
            _events.emit("Préférences enregistrées.")
        }
    }

    fun resetDemo() {
        viewModelScope.launch {
            repository.resetDemo()
            _searchQuery.value = ""
            _selectedFilter.value = MarcheFilter.TOUS
            _editorTarget.value = EditorTarget.None
            _events.emit("Données de démonstration réinitialisées (6 marchés).")
        }
    }

    private fun computeKpis(
        marches: List<MarcheWithChecklist>,
        refDate: DemoDate
    ): DashboardKpis {
        val total = marches.size
        val avg = if (total == 0) {
            0
        } else {
            Math.round(marches.map { it.marche.avancementPct }.average()).toInt()
        }
        val completed = marches.filter { it.statut(refDate) == MarcheStatut.ACHEVE }
        val overdue = marches.filter { it.statut(refDate) == MarcheStatut.EN_RETARD }
        val inProgress = marches.filter { it.statut(refDate) == MarcheStatut.EN_COURS }

        return DashboardKpis(
            totalCount = total,
            averageProgressPct = avg,
            completedCount = completed.size,
            overdueCount = overdue.size,
            inProgressCount = inProgress.size,
            totalBudgetDh = marches.sumOf { it.marche.montantDh },
            completedBudgetDh = completed.sumOf { it.marche.montantDh },
            overdueBudgetDh = overdue.sumOf { it.marche.montantDh },
            totalChecklistReceived = marches.sumOf { it.checklistReceivedCount },
            totalChecklistExpected = marches.sumOf { it.checklistTotalCount }
        )
    }

    private fun applySearchAndFilter(
        marches: List<MarcheWithChecklist>,
        query: String,
        filter: MarcheFilter,
        refDate: DemoDate
    ): List<MarcheWithChecklist> {
        val normalizedQuery = query.trim().lowercase(Locale.FRANCE)
        return marches.filter { item ->
            val m = item.marche
            val matchesFilter = when (filter) {
                MarcheFilter.TOUS -> true
                MarcheFilter.EN_COURS -> item.statut(refDate) == MarcheStatut.EN_COURS
                MarcheFilter.ACHEVES -> item.statut(refDate) == MarcheStatut.ACHEVE
                MarcheFilter.EN_RETARD -> item.statut(refDate) == MarcheStatut.EN_RETARD
            }
            val matchesQuery = if (normalizedQuery.isEmpty()) {
                true
            } else {
                m.reference.lowercase(Locale.FRANCE).contains(normalizedQuery) ||
                    m.commune.lowercase(Locale.FRANCE).contains(normalizedQuery) ||
                    m.entreprise.lowercase(Locale.FRANCE).contains(normalizedQuery) ||
                    m.objet.lowercase(Locale.FRANCE).contains(normalizedQuery)
            }
            matchesFilter && matchesQuery
        }
    }

    class Factory(private val repository: MarcheRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MarchesViewModel::class.java)) {
                return MarchesViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
