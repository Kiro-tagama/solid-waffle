package com.example.solidwaffleapp.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.solidwaffleapp.data.model.Profile
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

private object SessionKeys {
    val token = stringPreferencesKey("auth_token")
    val id = stringPreferencesKey("user_id")
    val name = stringPreferencesKey("user_name")
    val email = stringPreferencesKey("user_email")
    val provider = stringPreferencesKey("user_provider")
}

class UserSessionStore(context: Context) {
    private val dataStore = context.applicationContext.userDataStore

    val profile = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { preferences ->
            val id = preferences[SessionKeys.id] ?: return@map null
            val name = preferences[SessionKeys.name] ?: return@map null
            val email = preferences[SessionKeys.email] ?: return@map null
            Profile(id, name, email, preferences[SessionKeys.provider] ?: "local")
        }

    suspend fun token(): String? = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[SessionKeys.token] }
        .first()

    suspend fun save(token: String, profile: Profile) {
        dataStore.edit { preferences ->
            preferences[SessionKeys.token] = token
            preferences[SessionKeys.id] = profile.id
            preferences[SessionKeys.name] = profile.name
            preferences[SessionKeys.email] = profile.email
            preferences[SessionKeys.provider] = profile.provider
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }
}
