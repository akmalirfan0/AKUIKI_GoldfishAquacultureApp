package com.example.goldfish.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.goldfish.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ActionCodeSettings

@Composable
fun ForgotPasswordScreen(navController: NavController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var emailSent by remember { mutableStateOf(false) } // Mengganti nama isSuccess agar lebih jelas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Bagian UI akan berubah berdasarkan status `emailSent`
        if (emailSent) {
            // Tampilan setelah email berhasil dikirim
            PasswordResetSuccessState(navController = navController)
        } else {
            // Tampilan form input awal
            InputFormState(
                email = email,
                onEmailChange = { email = it },
                isLoading = isLoading,
                onSendClick = {
                    if (email.isNotBlank()) {
                        isLoading = true

                        val actionCodeSettings = ActionCodeSettings.newBuilder()
                            .setUrl("https://goldfish-01.firebaseapp.com") // URL placeholder, tidak akan dipakai di Android
                            .setHandleCodeInApp(true) // PENTING
                            .setAndroidPackageName(
                                "com.example.goldfish", // PASTIKAN SESUAI DENGAN PACKAGE NAME ANDA
                                true,
                                "1"
                            )
                            .build()

                        FirebaseAuth.getInstance().sendPasswordResetEmail(email, actionCodeSettings)
                            .addOnCompleteListener { task ->
                                isLoading = false
                                if (task.isSuccessful) {
                                    emailSent = true // Ubah state untuk menampilkan layar sukses
                                } else {
                                   val exception = task.exception

                                    val errorMessage = when (exception) {
                                        is com.google.firebase.auth.FirebaseAuthInvalidUserException -> "Email tidak terdaftar."
                                        else -> "Gagal mengirim email. Silakan coba lagi."
                                    }

                                    Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                                }
                            }
                    } else {
                        Toast.makeText(context, "Silakan masukkan email Anda", Toast.LENGTH_SHORT).show()
                    }
                },
                navController = navController
            )
        }
    }
}

@Composable
fun InputFormState(
    email: String,
    onEmailChange: (String) -> Unit,
    isLoading: Boolean,
    onSendClick: () -> Unit,
    navController: NavController
) {
    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "Logo",
        modifier = Modifier.height(150.dp)
    )

    Text("Reset Password", style = MaterialTheme.typography.headlineMedium)

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        "Masukkan email Anda, kami akan mengirimkan tautan untuk mengatur ulang kata sandi.",
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(24.dp))

    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text("Email Anda") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = TextStyle(color = Color.Black)
    )

    Spacer(modifier = Modifier.height(24.dp))

    if (isLoading) {
        CircularProgressIndicator()
    } else {
        Button(
            onClick = onSendClick,
            modifier = Modifier.fillMaxWidth()
            // Baris 'enabled' sudah dihapus dari sini
        ) {
            Text("Kirim Tautan Reset")
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    TextButton(onClick = { navController.popBackStack() }) {
        Text("Kembali ke Login")
    }
}

@Composable
fun PasswordResetSuccessState(navController: NavController) {
    Icon(
        imageVector = Icons.Filled.MarkEmailRead,
        contentDescription = "Email Sent",
        modifier = Modifier.size(100.dp),
        tint = MaterialTheme.colorScheme.primary
    )

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        "Tautan Terkirim!",
        style = MaterialTheme.typography.headlineMedium
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        "Silakan periksa kotak masuk email Anda untuk instruksi selanjutnya.",
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(32.dp))

    Button(
        onClick = { navController.popBackStack() }, // Kembali ke halaman sebelumnya (Login)
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Kembali ke Login")
    }
}