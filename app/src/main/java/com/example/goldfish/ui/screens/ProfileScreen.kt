package com.example.goldfish.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.goldfish.R
import com.example.goldfish.viewmodel.ProfileViewModel
import com.example.goldfish.ui.components.AquaticTopBar
import com.example.goldfish.ui.theme.AppColors
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.text.style.TextAlign

@Composable
fun ProfileScreen(navController: NavHostController, viewModel: ProfileViewModel = viewModel()) {
    val name by viewModel.name.collectAsState()
    val email by viewModel.email.collectAsState()
    val isEditing by viewModel.isEditing.collectAsState()
    val profileImageUri by viewModel.profileImageUri.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isEmailVerified by viewModel.isEmailVerified.collectAsState()
    val providerId by viewModel.providerId.collectAsState()
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPasswordFields by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.setProfileImageUri(it) } }

    Scaffold(
        topBar = {
            AquaticTopBar(
                title = "Profil",
                showBack = true,
                onBackClick = { navController.navigate("dashboard") }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = AppColors.BlueLight) {
                // Logika onClick yang sudah diperbaiki dari sebelumnya
                val navLogic: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                // ... (Kode NavigationBarItem Anda sudah benar) ...
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Dashboard", tint = Color.Black) },
                    label = { Text("Dashboard", color = AppColors.DarkText) },
                    selected = currentRoute == "dashboard",
                    onClick = { navLogic("dashboard") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Kontrol", tint = Color.Black) },
                    label = { Text("Kontrol", color = AppColors.DarkText) },
                    selected = currentRoute == "control",
                    onClick = { navLogic("control") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Tune, contentDescription = "Parameter", tint = Color.Black) },
                    label = { Text("Parameter", color = AppColors.DarkText) },
                    selected = currentRoute == "settings",
                    onClick = { if (currentRoute != "settings") navLogic("settings") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "Riwayat", tint = Color.Black) },
                    label = { Text("Riwayat", color = AppColors.DarkText) },
                    selected = currentRoute == "history",
                    onClick = { navLogic("history") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil", tint = Color.Black) },
                    label = { Text("Profil", color = AppColors.DarkText) },
                    selected = currentRoute == "profile",
                    onClick = { navLogic("profile") }
                )
            }
        },
        containerColor = Color(0xFFE0F7FA)
    ) { padding ->
        // --- PERUBAHAN UTAMA DI SINI ---
        // 1. Tambahkan .verticalScroll() agar bisa di-scroll jika layar SANGAT kecil
        // 2. Ubah .padding(24.dp) menjadi padding horizontal dan vertikal yang lebih kecil
        // 3. Hapus Spacer(Modifier.weight(1f))
        // 4. Kurangi semua Modifier.height() dan padding vertikal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding) // Terapkan padding dari Scaffold
                .verticalScroll(rememberScrollState()) // Izinkan scroll jika perlu
                .padding(horizontal = 24.dp, vertical = 12.dp), // Padding atas & bawah dikurangi
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp)) // Dikurangi dari 16dp

            Image(
                painter = rememberAsyncImagePainter(profileImageUri ?: R.drawable.ic_user),
                contentDescription = "Foto Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(90.dp) // Ukuran 90dp (lebih kecil dari 120dp)
                    .clip(CircleShape)
                    .clickable { imagePickerLauncher.launch("image/*") }
            )

            Spacer(modifier = Modifier.height(12.dp)) // Dikurangi dari 16dp

            if (isEditing) {
                // ... (Bagian 'isEditing' tidak perlu diubah, sudah padat) ...
                OutlinedTextField(
                    value = name,
                    onValueChange = viewModel::updateName,
                    label = { Text("Nama", color = Color.Black) },
                    textStyle = LocalTextStyle.current.copy(color = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Email", color = Color.Black) },
                    textStyle = LocalTextStyle.current.copy(color = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp)) // Dikurangi dari 20dp
                Button(
                    onClick = {
                        viewModel.saveChanges { _, message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Perubahan")
                }
            } else {
                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                // Spacer(modifier = Modifier.height(4.dp)) // Dihapus, terlalu banyak
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(email, color = Color.Gray, fontSize = 13.sp) // Ukuran font diperkecil
                    Spacer(modifier = Modifier.width(8.dp))
                    when (providerId) {
                        "google.com" -> {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_google_logo),
                                contentDescription = "Login dengan Google",
                                modifier = Modifier.size(16.dp),
                                tint = Color.Unspecified
                            )
                        }
                        "password" -> {
                            if (isEmailVerified) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Email Terverifikasi",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                if (providerId == "password" && !isEmailVerified) {
                    Spacer(modifier = Modifier.height(4.dp)) // Dikurangi dari 8dp
                    TextButton(
                        onClick = {
                            viewModel.resendVerificationEmail { _, message ->
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.height(36.dp) // Beri tinggi tetap agar tidak "lompat"
                    ) {
                        Text("Email belum diverifikasi. Kirim ulang?", fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp)) // Dikurangi dari 20dp
                Button(
                    onClick = { viewModel.toggleEdit() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Profil")
                }
            }

            Spacer(modifier = Modifier.height(16.dp)) // Dikurangi dari 24dp

            if (showPasswordFields) {
                // ... (Bagian 'showPasswordFields' tidak perlu diubah, sudah padat) ...
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    label = { Text("Password Lama") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Password Baru") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Konfirmasi Password Baru") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val user = auth.currentUser
                        if (user != null && user.email != null) {
                            val credential = EmailAuthProvider.getCredential(user.email!!, oldPassword)
                            user.reauthenticate(credential)
                                .addOnSuccessListener {
                                    if (newPassword == confirmPassword) {
                                        user.updatePassword(newPassword)
                                            .addOnSuccessListener {
                                                Toast.makeText(context, "Password berhasil diperbarui", Toast.LENGTH_SHORT).show()
                                                oldPassword = ""
                                                newPassword = ""
                                                confirmPassword = ""
                                                showPasswordFields = false
                                            }
                                            .addOnFailureListener {
                                                Toast.makeText(context, "Gagal update password: ${it.message}", Toast.LENGTH_SHORT).show()
                                            }
                                    } else {
                                        Toast.makeText(context, "Password baru tidak cocok", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .addOnFailureListener {
                                    Toast.makeText(context, "Password lama salah", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Password Baru")
                }
                Spacer(modifier = Modifier.height(4.dp)) // Dikurangi dari 8dp
                TextButton(
                    onClick = { showPasswordFields = false },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Batal")
                }
            } else {
                Button(
                    onClick = { showPasswordFields = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ubah Kata Sandi")
                }
            }

            Spacer(modifier = Modifier.height(8.dp)) // Dikurangi dari 12dp

            // Padding vertikal pada Divider dikurangi drastis
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            AboutAppSection()

            // --- SPACER DENGAN WEIGHT(1f) DIHAPUS ---
            // Spacer(modifier = Modifier.weight(1f)) // <--- INI DIHAPUS

            // Tambahkan spacer standar untuk memberi jarak sebelum tombol Keluar
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    auth.signOut()
                    navController.navigate("login") {
                        popUpTo(0)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Keluar", color = Color.White)
            }
            // Spacer terakhir dihapus agar tidak ada ruang kosong di bawah tombol Keluar
        }
    }
}

@Composable
fun AboutAppSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp) // Memberi jarak antara judul & teks
    ) {
        Text(
            text = "Tentang Aplikasi",
            style = MaterialTheme.typography.titleMedium, // Dibuat sedikit lebih besar
            fontWeight = FontWeight.Bold,
            // modifier = Modifier.padding(bottom = 12.dp), // Dihapus, diganti verticalArrangement
            color = MaterialTheme.colorScheme.onSurfaceVariant // Warna kontras yang lebih baik
        )
        Text(
            text = "Aplikasi ini dirancang sebagai sistem pemantauan dan pengendalian "
                    + "budidaya ikan koki berbasis Internet of Things (IoT). Melalui antarmuka Android, "
                    + "pengguna dapat memantau suhu, pH, dan ketinggian air kolam secara real-time, "
                    + "serta mengatur pemberian pakan dan penggantian air secara terjadwal. "
                    + "Tujuan utama aplikasi ini adalah membantu pembudidaya meningkatkan efisiensi "
                    + "dan menjaga stabilitas kualitas lingkungan perairan agar ikan tumbuh optimal.",
            style = MaterialTheme.typography.bodyMedium, // Dibuat sedikit lebih besar
            color = MaterialTheme.colorScheme.onSurfaceVariant, // Warna kontras yang lebih baik
            textAlign = TextAlign.Justify
        )
    }
}