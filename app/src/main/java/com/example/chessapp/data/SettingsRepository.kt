package com.example.chessapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default time per player when nothing has been saved yet. */
const val DEFAULT_MINUTES = 10

// One DataStore file ("settings") for the whole app
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Saves and reads the app's settings on the phone's storage. */
class SettingsRepository(private val context: Context) {

    private val minutesKey = intPreferencesKey("minutes_per_player")

    /** Minutes per player; emits again every time the value changes. */
    val minutesPerPlayer: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[minutesKey] ?: DEFAULT_MINUTES
    }

    suspend fun setMinutesPerPlayer(minutes: Int) {
        context.dataStore.edit { prefs -> prefs[minutesKey] = minutes }
    }
}
