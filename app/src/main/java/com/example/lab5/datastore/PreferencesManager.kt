package com.example.lab5.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PreferencesManager(private val context: Context) {

    private val Context.dataStore by preferencesDataStore("settings")

    companion object {
        val LAST_QUERY = stringPreferencesKey("last_query")
    }

    val lastQueryFlow: Flow<String?> =
        context.dataStore.data.map {
            it[LAST_QUERY]
        }

    suspend fun saveQuery(query: String) {
        context.dataStore.edit {
            it[LAST_QUERY] = query
        }
    }
}