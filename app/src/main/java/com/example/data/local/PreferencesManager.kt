package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.DateUtils
import com.example.util.DemoDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "suivi_marches_prefs"
)

data class AppPreferences(
    val demoInitialized: Boolean = false,
    val referenceDateIso: String = DemoDate.DEFAULT_DEMO_REF.toIso(),
    val organizationLabel: String = "Cellule Démo — Travaux Fictifs",
    val authorLabel: String = "Service Suivi (Exemple)"
) {
    val referenceDate: DemoDate
        get() = DateUtils.parseIso(referenceDateIso) ?: DemoDate.DEFAULT_DEMO_REF
}

class PreferencesManager(context: Context) {
    private val dataStore = context.applicationContext.appPreferencesDataStore

    private object Keys {
        val DEMO_INITIALIZED = booleanPreferencesKey("demo_initialized")
        val REFERENCE_DATE_ISO = stringPreferencesKey("reference_date_iso")
        val ORGANIZATION_LABEL = stringPreferencesKey("organization_label")
        val AUTHOR_LABEL = stringPreferencesKey("author_label")
    }

    val preferencesFlow: Flow<AppPreferences> = dataStore.data.map { prefs ->
        AppPreferences(
            demoInitialized = prefs[Keys.DEMO_INITIALIZED] ?: false,
            referenceDateIso = prefs[Keys.REFERENCE_DATE_ISO] ?: DemoDate.DEFAULT_DEMO_REF.toIso(),
            organizationLabel = prefs[Keys.ORGANIZATION_LABEL] ?: "Cellule Démo — Travaux Fictifs",
            authorLabel = prefs[Keys.AUTHOR_LABEL] ?: "Service Suivi (Exemple)"
        )
    }

    suspend fun getSnapshot(): AppPreferences = preferencesFlow.first()

    suspend fun markDemoInitialized() {
        dataStore.edit { prefs ->
            prefs[Keys.DEMO_INITIALIZED] = true
            if (prefs[Keys.REFERENCE_DATE_ISO].isNullOrBlank()) {
                prefs[Keys.REFERENCE_DATE_ISO] = DemoDate.DEFAULT_DEMO_REF.toIso()
            }
        }
    }

    suspend fun updateReferenceDate(date: DemoDate) {
        dataStore.edit { prefs ->
            prefs[Keys.REFERENCE_DATE_ISO] = date.toIso()
        }
    }

    suspend fun updateReportHeaders(organization: String, author: String) {
        dataStore.edit { prefs ->
            prefs[Keys.ORGANIZATION_LABEL] = organization.trim().ifEmpty { "Cellule Démo — Travaux Fictifs" }
            prefs[Keys.AUTHOR_LABEL] = author.trim().ifEmpty { "Service Suivi (Exemple)" }
        }
    }

    suspend fun resetPreferencesToDefaults() {
        dataStore.edit { prefs ->
            prefs[Keys.DEMO_INITIALIZED] = true
            prefs[Keys.REFERENCE_DATE_ISO] = DemoDate.DEFAULT_DEMO_REF.toIso()
            prefs[Keys.ORGANIZATION_LABEL] = "Cellule Démo — Travaux Fictifs"
            prefs[Keys.AUTHOR_LABEL] = "Service Suivi (Exemple)"
        }
    }
}
