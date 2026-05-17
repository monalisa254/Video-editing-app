package com.example.videoeditingapp.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserManager(private val context: Context) {

    companion object {
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PASSWORD = stringPreferencesKey("user_password")
    }

    val userEmail: Flow<String?> = context.dataStore.data.map { it[USER_EMAIL] }
    val userPassword: Flow<String?> = context.dataStore.data.map { it[USER_PASSWORD] }

    suspend fun saveUser(email: String, password: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_EMAIL] = email
            preferences[USER_PASSWORD] = password
        }
    }

    suspend fun clearUser() {
        context.dataStore.edit { it.clear() }
    }
}
