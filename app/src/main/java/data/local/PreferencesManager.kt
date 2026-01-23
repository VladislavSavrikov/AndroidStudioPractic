// PreferencesManager.kt - НОВЫЙ файл
package com.example.collegeschedule.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {
    companion object {
        val FAVORITE_GROUPS_KEY = stringSetPreferencesKey("favorite_groups")
        val SELECTED_GROUP_KEY = stringSetPreferencesKey("selected_group")
    }

    // commit: "feat: implement DataStore for favorite groups and selection"
    // Реализовано локальное хранилище для избранных групп и выбранной группы
    suspend fun addFavoriteGroup(groupName: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[FAVORITE_GROUPS_KEY] ?: emptySet()
            preferences[FAVORITE_GROUPS_KEY] = current + groupName
        }
    }

    suspend fun removeFavoriteGroup(groupName: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[FAVORITE_GROUPS_KEY] ?: emptySet()
            preferences[FAVORITE_GROUPS_KEY] = current - groupName
        }
    }

    val favoriteGroups: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[FAVORITE_GROUPS_KEY] ?: emptySet()
        }

    suspend fun saveSelectedGroup(groupName: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_GROUP_KEY] = setOf(groupName)
        }
    }

    val selectedGroup: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[SELECTED_GROUP_KEY]?.firstOrNull()
        }
}