package com.example.goldfish.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.goldfish.datastore.NotificationDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class NotificationItem(
    val title: String,
    val message: String,
    val timestamp: Long
)

class NotificationViewModel(application: Application) : AndroidViewModel(application) {

    private val notificationDataStore = NotificationDataStore(application.applicationContext)

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            notificationDataStore.getNotifications().collect {
                _notifications.value = it
            }
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            notificationDataStore.clearAllNotifications()
            _notifications.value = emptyList()
        }
    }
}
