package com.securescope.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.securescope.domain.models.AppPreferences
import com.securescope.domain.repositories.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.secureScopeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "secure_scope_preferences"
)

class DataStorePreferencesRepository(
    private val context: Context
) : PreferencesRepository {

    override fun observePreferences(): Flow<AppPreferences> =
        context.secureScopeDataStore.data
            .catch { error ->
                if (error is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw error
                }
            }
            .map { prefs ->
                AppPreferences(
                    maxFileSizeMb = prefs[KEY_MAX_FILE_SIZE_MB] ?: 50,
                    maxFileCount = prefs[KEY_MAX_FILE_COUNT] ?: 10_000,
                    maxNestingDepth = prefs[KEY_MAX_NESTING_DEPTH] ?: 16,
                    redactPathsInLogs = prefs[KEY_REDACT_PATHS] ?: true
                )
            }

    override suspend fun updateLimits(maxFileSizeMb: Int, maxFileCount: Int, maxNestingDepth: Int) {
        context.secureScopeDataStore.edit { prefs ->
            prefs[KEY_MAX_FILE_SIZE_MB] = maxFileSizeMb.coerceIn(1, 512)
            prefs[KEY_MAX_FILE_COUNT] = maxFileCount.coerceIn(10, 100_000)
            prefs[KEY_MAX_NESTING_DEPTH] = maxNestingDepth.coerceIn(2, 64)
        }
    }

    override suspend fun updateRedactPathsInLogs(redact: Boolean) {
        context.secureScopeDataStore.edit { prefs ->
            prefs[KEY_REDACT_PATHS] = redact
        }
    }

    companion object {
        private val KEY_MAX_FILE_SIZE_MB = intPreferencesKey("max_file_size_mb")
        private val KEY_MAX_FILE_COUNT = intPreferencesKey("max_file_count")
        private val KEY_MAX_NESTING_DEPTH = intPreferencesKey("max_nesting_depth")
        private val KEY_REDACT_PATHS = booleanPreferencesKey("redact_paths_in_logs")
    }
}
