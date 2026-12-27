package com.northfield.depositlens.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.depositLensDataStore: DataStore<Preferences> by preferencesDataStore(name = "deposit_lens_prefs")

data class UserPreferences(
    val dynamicColorEnabled: Boolean = false,
    val proPreviewEnabled: Boolean = false,
    val activeUnitId: String? = null,
    val lastSyncedIso: String? = null,
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val PRO_PREVIEW = booleanPreferencesKey("pro_preview_enabled")
        val ACTIVE_UNIT_ID = stringPreferencesKey("active_unit_id")
        val LAST_SYNCED_ISO = stringPreferencesKey("last_synced_iso")
    }

    val preferencesFlow: Flow<UserPreferences> = context.depositLensDataStore.data.map { prefs ->
        UserPreferences(
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            proPreviewEnabled = prefs[Keys.PRO_PREVIEW] ?: false,
            activeUnitId = prefs[Keys.ACTIVE_UNIT_ID],
            lastSyncedIso = prefs[Keys.LAST_SYNCED_ISO],
        )
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.depositLensDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.depositLensDataStore.edit { it[Keys.PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setActiveUnitId(unitId: String?) {
        withContext(Dispatchers.IO) {
            context.depositLensDataStore.edit { prefs ->
                if (unitId == null) {
                    prefs.remove(Keys.ACTIVE_UNIT_ID)
                } else {
                    prefs[Keys.ACTIVE_UNIT_ID] = unitId
                }
            }
        }
    }

    suspend fun setLastSyncedIso(isoTimestamp: String) {
        withContext(Dispatchers.IO) {
            context.depositLensDataStore.edit { it[Keys.LAST_SYNCED_ISO] = isoTimestamp }
        }
    }
}
