package com.example.goldfish.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.goldfish.R
import com.example.goldfish.utils.GoogleAuthClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.ActionCodeSettings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var registrationSuccess by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    val googleAuthClient = remember { GoogleAuthClient(context) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                coroutineScope.launch {
                    val signInSuccessful = googleAuthClient.signInWithIntent(
                        intent = result.data ?: return@launch
                    )
                    if (signInSuccessful) {
                        val user = FirebaseAuth.getInstance().currentUser
                        val userName = user?.displayName ?: "Pengguna"
                        val welcomeMessage = "Selamat datang, $userName!"
                        Toast.makeText(context, welcomeMessage, Toast.LENGTH_SHORT).show()

                        navController.navigate("dashboard") {
                            popUpTo("register") { inclusive = true }
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        Toast.makeText(context, "Registrasi Google gagal.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // STATE 1: Tampilkan layar sukses jika registrasi email berhasil
        if (registrationSuccess) {
            RegistrationSuccessState(navController = navController)
        } else {
            // STATE 2: Tampilkan form registrasi jika belum berhasil
            RegistrationForm(
                navController = navController,
                fullName = fullName, // Pass state nama
                onFullNameChange = { fullName = it }, // Pass event change
                email = email,
                onEmailChange = { email = it },
                password = password,
                onPasswordChange = { password = it },
                confirmPassword = confirmPassword,
                onConfirmPasswordChange = { confirmPassword = it },
                isLoading = isLoading,
                onRegisterClick = {
                    // Validasi input
                    if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
                        return@RegistrationForm
                    }
                    if (password != confirmPassword) {
                        Toast.makeText(context, "Konfirmasi password tidak cocok", Toast.LENGTH_SHORT).show()
                        return@RegistrationForm
                    }

                    isLoading = true
                    FirebaseAuth.getInstance()
                        .createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val user = task.result?.user
                                val profileUpdates = UserProfileChangeRequest.Builder()
                                    .setDisplayName(fullName)
                                    .build()

                                user?.updateProfile(profileUpdates)?.addOnCompleteListener { profileTask -> // <-- PASTIKAN ANDA MENAMAKAN PARAMETER INI
                                    if (profileTask.isSuccessful) { // <-- LALU GUNAKAN DI SINI

                                        // Kode ActionCodeSettings yang sudah benar
                                        val actionCodeSettings = ActionCodeSettings.newBuilder()
                                            .setUrl("https://goldfish-01.firebaseapp.com") // URL placeholder
                                            .setHandleCodeInApp(true)
                                            .setAndroidPackageName(
                                                "com.example.goldfish", // Sesuaikan dengan package name Anda
                                                true,
                                                "1"
                                            )
                                            .build()

                                        user.sendEmailVerification(actionCodeSettings).addOnCompleteListener { verificationTask ->
                                            isLoading = false
                                            if (verificationTask.isSuccessful) {
                                                registrationSuccess = true
                                            } else {
                                                // Tampilkan pesan error asli dari Firebase
                                                Toast.makeText(context, "Gagal: ${verificationTask.exception?.message}", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    } else {
                                        isLoading = false
                                        Toast.makeText(context, "Gagal menyimpan nama.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            } else {
                                isLoading = false
                                Toast.makeText(context, "Email sudah digunakan", Toast.LENGTH_LONG).show()
                            }
                        }
                },
                onGoogleRegisterClick = {
                    coroutineScope.launch {
                        val signInIntentSender = googleAuthClient.signIn()
                        launcher.launch(
                            IntentSenderRequest.Builder(
                                signInIntentSender ?: return@launch
                            ).build()
                        )
                    }
                }
            )
        }
    }
}


@Composable
fun RegistrationForm(
    navController: NavController,
    fullName: String, // Tambahkan parameter nama
    onFullNameChange: (String) -> Unit, // Tambahkan parameter event
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    isLoading: Boolean,
    onRegisterClick: () -> Unit,
    onGoogleRegisterClick: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "Logo",
        modifier = Modifier.height(150.dp)
    )
    Text("Register", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(5.dp))

    OutlinedTextField(
        value = fullName,
        onValueChange = onFullNameChange, // Hubungkan ke parameter
        label = { Text("Nama Lengkap") },
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(color = Color.Black)
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text("Email") },
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(color = Color.Black)
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("Password") },
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(color = Color.Black),
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), // TAMBAHAN
        trailingIcon = { // TAMBAHAN
            val image = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(imageVector = image, contentDescription = if (passwordVisible) "Hide password" else "Show password")
            }
        }
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = confirmPassword,
        onValueChange = onConfirmPasswordChange,
        label = { Text("Confirm Password") },
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(color = Color.Black),
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), // TAMBAHAN
        trailingIcon = { // TAMBAHAN
            val image = if (confirmPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility
            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                Icon(imageVector = image, contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password")
            }
        }
    )
    Spacer(modifier = Modifier.height(24.dp))

    // HANYA ADA SATU BLOK INI UNTUK TOMBOL REGISTER EMAIL
    if (isLoading) {
        CircularProgressIndicator()
    } else {
        Button(onClick = onRegisterClick, modifier = Modifier.fillMaxWidth()) {
            Text("Register")
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    Text("atau daftar dengan")
    Spacer(modifier = Modifier.height(16.dp))

    // Tombol untuk register dengan Google
    Button(
        onClick = onGoogleRegisterClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_google_logo),
            contentDescription = "Google Logo",
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Lanjutkan dengan Google", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Spacer(modifier = Modifier.height(16.dp))
    TextButton(onClick = { navController.navigate("login") }) {
        Text("Already have an account? Login")
    }
}

@Composable
fun RegistrationSuccessState(navController: NavController) {
    Icon(
        imageVector = Icons.Filled.Email,
        contentDescription = "Success",
        modifier = Modifier.size(100.dp),
        tint = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(24.dp))
    Text("Registrasi Berhasil!", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        "Kami telah mengirimkan tautan verifikasi ke email Anda. Silakan periksa kotak masuk untuk melanjutkan.",
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(32.dp))
    Button(
        onClick = {
            navController.navigate("login") {
                popUpTo("register") { inclusive = true }
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Kembali ke Login")
    }
}