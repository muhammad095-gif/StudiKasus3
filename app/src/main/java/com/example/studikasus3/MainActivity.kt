package com.example.studikasus3

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.util.*

data class User(
    val nim: String = "",
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val tglLahir: String = ""
)

object UserRepository {
    var user by mutableStateOf(User())
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SimpleAuthApp()
        }
    }
}

@Composable
fun SimpleAuthApp() {
    val navController = rememberNavController()

    MaterialTheme {
        Scaffold(
            topBar = { TopHeader() }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = "login",
                modifier = Modifier.padding(paddingValues)
            ) {
                composable("login") { LoginScreen(navController) }
                composable("register") { RegistrationScreen(navController) }
                composable("detail") { DetailScreen(navController) }
            }
        }
    }
}

@Composable
fun TopHeader() {
    val user = UserRepository.user
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "NIM: ${if (user.nim.isBlank()) "-" else user.nim}", style = MaterialTheme.typography.titleMedium)
            Text(text = "Nama: ${if (user.nama.isBlank()) "-" else user.nama}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun RegistrationScreen(navController: NavHostController) {
    val context = LocalContext.current

    var nim by rememberSaveable { mutableStateOf(UserRepository.user.nim) }
    var nama by rememberSaveable { mutableStateOf(UserRepository.user.nama) }
    var email by rememberSaveable { mutableStateOf(UserRepository.user.email) }
    var tgl by rememberSaveable { mutableStateOf(UserRepository.user.tglLahir) }

    val calendar = Calendar.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Halaman Registrasi", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = nim,
            onValueChange = { nim = it },
            label = { Text("NIM") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = tgl,
            onValueChange = {},
            label = { Text("Tanggal Lahir") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            trailingIcon = {
                TextButton(onClick = {
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            tgl = String.format("%02d/%02d/%04d", day, month + 1, year)
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    Text("Pilih")
                }
            }
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (nim.isBlank() || nama.isBlank() || email.isBlank() || tgl.isBlank()) {
                    Toast.makeText(context, "Isi semua field", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                UserRepository.user = User(nim, nama, email, "", tgl)
                Toast.makeText(context, "Berhasil mendaftar", Toast.LENGTH_SHORT).show()
                navController.navigate("detail")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("DAFTAR")
        }
    }
}

@Composable
fun LoginScreen(navController: NavHostController) {
    val context = LocalContext.current
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Halaman Login", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (email == UserRepository.user.email) {
                        Toast.makeText(context, "Login berhasil", Toast.LENGTH_SHORT).show()
                        navController.navigate("detail")
                    } else {
                        Toast.makeText(context, "Login gagal: email tidak terdaftar", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("LOGIN")
            }

            Button(
                onClick = { navController.navigate("register") },
                modifier = Modifier.weight(1f)
            ) {
                Text("DAFTAR")
            }
        }
    }
}

@Composable
fun DetailScreen(navController: NavHostController) {
    val user = UserRepository.user

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Halaman Detail", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(12.dp))
        Text("NIM: ${user.nim}")
        Text("Nama: ${user.nama}")
        Text("Email: ${user.email}")

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { navController.navigate("register") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("DAFTAR")
        }
    }
}

