package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.piNexusDataStore: DataStore<Preferences> by preferencesDataStore(name = "pinexus_prefs")

data class StoredPiPreferences(
    val completedChecklistIds: Set<String> = emptySet(),
    val appName: String = "PiNexus Ad & Utility Hub",
    val appDomainUrl: String = "https://example.com",
    val validationKey: String = "",
    val isSandboxMode: Boolean = true,
    val bannerEnabled: Boolean = true
)

class PiPreferencesStore(private val context: Context) {

    private object Keys {
        val COMPLETED_CHECKLIST = stringSetPreferencesKey("completed_checklist_ids")
        val APP_NAME = stringPreferencesKey("pi_app_name")
        val APP_DOMAIN_URL = stringPreferencesKey("pi_app_domain_url")
        val VALIDATION_KEY = stringPreferencesKey("pi_validation_key")
        val SANDBOX_MODE = booleanPreferencesKey("pi_sandbox_mode")
        val BANNER_ENABLED = booleanPreferencesKey("pi_banner_enabled")
    }

    val preferencesFlow: Flow<StoredPiPreferences> = context.piNexusDataStore.data.map { prefs ->
        StoredPiPreferences(
            completedChecklistIds = prefs[Keys.COMPLETED_CHECKLIST] ?: emptySet(),
            appName = prefs[Keys.APP_NAME] ?: "PiNexus Ad & Utility Hub",
            appDomainUrl = prefs[Keys.APP_DOMAIN_URL] ?: "https://example.com",
            validationKey = prefs[Keys.VALIDATION_KEY] ?: "",
            isSandboxMode = prefs[Keys.SANDBOX_MODE] ?: true,
            bannerEnabled = prefs[Keys.BANNER_ENABLED] ?: true
        )
    }

    suspend fun toggleChecklistItem(itemId: String) {
        context.piNexusDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_CHECKLIST]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(itemId)) current.remove(itemId) else current.add(itemId)
            prefs[Keys.COMPLETED_CHECKLIST] = current
        }
    }

    suspend fun setSandboxMode(enabled: Boolean) {
        context.piNexusDataStore.edit { prefs ->
            prefs[Keys.SANDBOX_MODE] = enabled
        }
    }

    suspend fun updateAppConfig(
        appName: String,
        appDomainUrl: String,
        validationKey: String,
        bannerEnabled: Boolean
    ) {
        context.piNexusDataStore.edit { prefs ->
            prefs[Keys.APP_NAME] = appName.trim().ifEmpty { "PiNexus Ad & Utility Hub" }
            prefs[Keys.APP_DOMAIN_URL] = appDomainUrl.trim()
            prefs[Keys.VALIDATION_KEY] = validationKey.trim()
            prefs[Keys.BANNER_ENABLED] = bannerEnabled
        }
    }
}
