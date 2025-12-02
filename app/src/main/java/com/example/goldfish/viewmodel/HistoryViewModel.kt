package com.example.goldfish.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goldfish.ui.history.HistoryItem
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query // <-- Pastikan import ini ada
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.TimeZone

private const val DOWNSAMPLE_THRESHOLD = 500

class HistoryViewModel : ViewModel() {

    private val historyRef = FirebaseDatabase
        .getInstance("https://goldfish-01-default-rtdb.asia-southeast1.firebasedatabase.app/")
        .getReference("history")

    private val _historyList = MutableStateFlow<List<HistoryItem>>(emptyList())
    val historyList: StateFlow<List<HistoryItem>> = _historyList

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadHistoryData(startDate: Long?, endDate: Long?) {
        _isLoading.value = true
        viewModelScope.launch {
            try {

                // --- PERBAIKAN LOGIKA KUERI DI SINI ---
                var query: Query // Deklarasikan variabel kueri

                if (startDate == null && endDate == null) {
                    // Skenario 1: Tidak ada filter (default)
                    query = historyRef.orderByKey().limitToLast(DOWNSAMPLE_THRESHOLD)

                } else {
                    // Skenario 2: Ada filter tanggal
                    query = historyRef.orderByChild("timestamp")

                    val offset = TimeZone.getDefault().rawOffset

                    if (startDate != null) {
                        // Kurangi 7 jam dari timestamp lokal agar cocok dengan
                        // cara Firebase (yang menganggapnya UTC) menyimpannya.
                        query = query.startAt((startDate - offset).toDouble())
                    }
                    if (endDate != null) {
                        query = query.endAt((endDate - offset).toDouble())
                    }
                }
                // --- AKHIR PERBAIKAN ---

                val snapshot = query.get().await()

                val list = snapshot.children.mapNotNull { data ->
                    data.getValue(HistoryItem::class.java)
                }

                val sortedList = list.sortedByDescending { it.timestamp }

                // Logika Downsampling (Penipisan Data)
                if (sortedList.size > DOWNSAMPLE_THRESHOLD) {
                    Log.d("HistoryViewModel", "Data terlalu besar (${sortedList.size}). Melakukan downsampling...")

                    val sampledList = mutableListOf<HistoryItem>()
                    val step = sortedList.size / DOWNSAMPLE_THRESHOLD

                    for (i in sortedList.indices step step) {
                        sampledList.add(sortedList[i])
                    }
                    _historyList.value = sampledList
                    Log.d("HistoryViewModel", "Downsampling selesai: ${sampledList.size} data poin.")

                } else {
                    _historyList.value = sortedList
                }

            } catch (e: Exception) {
                Log.e("HistoryViewModel", "Gagal memuat riwayat: ${e.message}", e) // Tambahkan 'e' untuk detail error
                _historyList.value = emptyList()
            }
            _isLoading.value = false
        }
    }
}