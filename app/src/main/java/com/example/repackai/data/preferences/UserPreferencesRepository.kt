package com.example.repackai.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.repackai.domain.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val SELECTED_ROLE = stringPreferencesKey("selected_role")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val selectedRoleFlow: Flow<UserRole> = context.dataStore.data.map { preferences ->
        val roleName = preferences[PreferencesKeys.SELECTED_ROLE] ?: UserRole.CUSTOMER.name
        try {
            UserRole.valueOf(roleName)
        } catch (e: Exception) {
            UserRole.CUSTOMER
        }
    }

    suspend fun saveSelectedRole(role: UserRole) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SELECTED_ROLE] = role.name
        }
    }

    val userNameFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.USER_NAME] ?: "Alex Morgan"
    }

    val userEmailFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.USER_EMAIL] ?: "alex.morgan@repackai.com"
    }
}
