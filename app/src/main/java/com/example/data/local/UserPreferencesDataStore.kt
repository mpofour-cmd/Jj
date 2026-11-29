package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "apna_kirana_prefs")

class UserPreferencesDataStore(private val context: Context) {

    private val KEY_LANGUAGE = stringPreferencesKey("language")
    private val KEY_GUEST_NAME = stringPreferencesKey("guest_name")
    private val KEY_GUEST_MOBILE = stringPreferencesKey("guest_mobile")
    private val KEY_SELECTED_LOCALITY = stringPreferencesKey("selected_locality")

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        if (prefs[KEY_LANGUAGE] == "HI") AppLanguage.HI else AppLanguage.EN
    }

    val guestMobileFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_GUEST_MOBILE] ?: ""
    }

    val guestNameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_GUEST_NAME] ?: ""
    }

    val selectedLocalityFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SELECTED_LOCALITY] ?: "Udaipura Main Market (464770)"
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[KEY_LANGUAGE] = language.name }
    }

    suspend fun saveGuestContact(name: String, mobile: String) {
        context.dataStore.edit {
            it[KEY_GUEST_NAME] = name
            it[KEY_GUEST_MOBILE] = mobile
        }
    }

    suspend fun setSelectedLocality(locality: String) {
        context.dataStore.edit { it[KEY_SELECTED_LOCALITY] = locality }
    }
}
