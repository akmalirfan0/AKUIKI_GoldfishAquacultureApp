package com.example.goldfish.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("profile_prefs")

object ProfilePreferences {
    private val PROFILE_IMAGE_URI = stringPreferencesKey("profile_image_uri")

    fun getProfileImageUri(context: Context): Flow<String?> {
        return context.dataStore.data.map { prefs ->
            prefs[PROFILE_IMAGE_URI]
        }
    }

    suspend fun saveProfileImageUri(context: Context, uri: String) {
        context.dataStore.edit { prefs ->
            prefs[PROFILE_IMAGE_URI] = uri
        }
    }
}
