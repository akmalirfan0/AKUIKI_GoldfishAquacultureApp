package com.example.goldfish.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.goldfish.datastore.ProfilePreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val profilePreferences = ProfilePreferences

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing

    private val _profileImageUri = MutableStateFlow<Uri?>(null)
    val profileImageUri: StateFlow<Uri?> = _profileImageUri

    // StateFlow BARU untuk status verifikasi
    private val _isEmailVerified = MutableStateFlow(false)
    val isEmailVerified: StateFlow<Boolean> = _isEmailVerified

    // StateFlow BARU untuk provider login
    private val _providerId = MutableStateFlow<String?>(null)
    val providerId: StateFlow<String?> = _providerId

    init {
        loadProfileData()
    }

    // Menggabungkan semua proses load
    // Di dalam ProfileViewModel.kt

// Di dalam ProfileViewModel.kt

    private fun loadProfileData() {
        viewModelScope.launch {
            try {
                // Memaksa muat ulang data user dari server Firebase
                auth.currentUser?.reload()?.await()

                val user = auth.currentUser
                user?.let {
                    _name.value = it.displayName ?: "Atur Nama Anda"
                    _email.value = it.email ?: "Email Tidak Tersedia"
                    _isEmailVerified.value = it.isEmailVerified

                    // --- LOGIKA BARU YANG LEBIH AKURAT UNTUK MENENTUKAN PROVIDER ---
                    val isGoogleProvider = it.providerData.any { provider ->
                        provider.providerId == "google.com"
                    }

                    if (isGoogleProvider) {
                        _providerId.value = "google.com"
                    } else {
                        // Jika tidak ada provider Google, kita anggap itu email/password
                        _providerId.value = "password" // Kita standarkan ke "password" agar konsisten
                    }
                }
            } catch (e: Exception) {
                // Tangani error jika gagal reload (misal: tidak ada koneksi internet)
            }

            // Muat URI gambar dari DataStore (ini tetap berjalan seperti biasa)
            profilePreferences.getProfileImageUri(getApplication()).collect { uriStr ->
                if (!uriStr.isNullOrEmpty()) {
                    _profileImageUri.value = Uri.parse(uriStr)
                }
            }
        }
    }
    fun updateName(newName: String) {
        _name.value = newName
    }

    fun toggleEdit() {
        if (!_isEditing.value) {
            // Muat ulang data terbaru dari Firebase saat mode edit dimulai
            // untuk memastikan data tidak basi
            loadProfileData()
        }
        _isEditing.value = !_isEditing.value
    }

    // Dipanggil saat pengguna memilih gambar baru dari galeri
    fun setProfileImageUri(uri: Uri) {
        _profileImageUri.value = uri // Tampilkan preview gambar baru
        // Langsung simpan URI ke DataStore secara lokal
        viewModelScope.launch {
            profilePreferences.saveProfileImageUri(getApplication(), uri.toString())
        }
    }

    // Fungsi ini sekarang hanya menyimpan NAMA ke Firebase
    fun saveChanges(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = auth.currentUser ?: return@launch

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(_name.value)
                .build()

            try {
                // Update profil pengguna di Firebase Auth
                user.updateProfile(profileUpdates).await()

                // Keluar dari mode edit
                _isEditing.value = false
                onResult(true, "Nama berhasil diperbarui.")
            } catch (e: Exception) {
                onResult(false, "Gagal memperbarui nama: ${e.message}")
            }
        }
    }

    fun resendVerificationEmail(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                auth.currentUser?.sendEmailVerification()?.await()
                onResult(true, "Email verifikasi telah dikirim ulang.")
            } catch (e: Exception) {
                onResult(false, "Gagal mengirim email: ${e.message}")
            }
        }
    }
}