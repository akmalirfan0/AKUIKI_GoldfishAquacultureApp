package com.example.goldfish.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.goldfish.viewmodel.NotificationItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class NotificationDataStore(private val context: Context) {

    private val gson = Gson()
    private val NOTIFICATIONS_KEY = stringPreferencesKey("notifications")

    suspend fun saveNotification(notification: NotificationItem) {
        val currentList = getNotificationsOnce()
        val updatedList = listOf(notification) + currentList.take(49) // Maksimal 50 item

        context.dataStore.edit { prefs ->
            prefs[NOTIFICATIONS_KEY] = gson.toJson(updatedList)
        }
    }

    fun getNotifications(): Flow<List<NotificationItem>> {
        return context.dataStore.data.map { prefs ->
            val json = prefs[NOTIFICATIONS_KEY] ?: "[]"
            val type = object : TypeToken<List<NotificationItem>>() {}.type
            gson.fromJson(json, type)
        }
    }

    private suspend fun getNotificationsOnce(): List<NotificationItem> {
        val prefs = context.dataStore.data.first()
        val json = prefs[NOTIFICATIONS_KEY] ?: "[]"
        val type = object : TypeToken<List<NotificationItem>>() {}.type
        return gson.fromJson(json, type)
    }

    suspend fun clearAllNotifications() {
        context.dataStore.edit { prefs ->
            prefs.remove(NOTIFICATIONS_KEY)
        }
    }
}
