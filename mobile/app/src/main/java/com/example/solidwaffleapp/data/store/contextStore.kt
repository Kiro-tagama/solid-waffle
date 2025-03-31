package com.example.solidwaffleapp.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.catch
import java.io.IOException

private const val DATA_STORE_NAME = "user_preferences"

private val Context.dataStore : DataStore<Preferences> by
preferencesDataStore(
    name = DATA_STORE_NAME
)

class contextStore(private val context: Context) {
    private val IS_USER_LOGGED_IN = booleanPreferencesKey("is_user_logged_in")

    val isLoggedIn = context.dataStore.data.catch { exception -> 
        if (exception is IOException) emit(emptyPreferences()) 
        else throw exception 
    }
    
    suspend fun saveLoginStatus(status: Boolean) {
        context.dataStore.edit { pref -> pref[IS_USER_LOGGED_IN] = status }
    }

    companion object {
        val isLoggedIn: Boolean get() = this.isLoggedIn

    }

}