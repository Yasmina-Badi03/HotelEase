package com.example.frontend.ui.client

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientProfileScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)

    // 🔹 Lire à chaque composition depuis SharedPreferences
    val firstName = prefs.getString("user_firstName", "Utilisateur") ?: "Utilisateur"
    val lastName = prefs.getString("user_lastName", "") ?: ""
    val email = prefs.getString("email", "Non renseigné") ?: "Non renseigné" // NOTE: email might differ, checking AuthViewModel from previous sessions... 
    // AuthViewModel uses `put("email", email)` in login body usually? 
    // Step 178 AuthViewModel DOES NOT SAVE EMAIL. 
    // I need to update AuthViewModel to save email and phone too.
    val phone = prefs.getString("phone", "Non renseigné") ?: "Non renseigné"
    val userId = prefs.getString("user_id", "Non disponible") ?: "Non disponible" // AuthViewModel saves "user_id" (Step 178)

    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(
                    Icons.Default.Logout,
                    contentDescription = null,
                    tint = Color(0xFF1C2459),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Déconnexion", fontWeight = FontWeight.Bold, color = Color(0xFF1C2459)) },
            text = { Text("Êtes-vous sûr de vouloir vous déconnecter ?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        prefs.edit().clear().apply() // Supprime toutes les infos du client
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) { Text("Déconnexion") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Annuler", color = Color.Gray) }
            }
        )
    }

    Scaffold(

    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Avatar avec initiales
            Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = Color(0xFF1C2459)) {
                Box(contentAlignment = Alignment.Center) {
                    val initials = buildString {
                        firstName.firstOrNull()?.uppercaseChar()?.let { append(it) }
                        lastName.firstOrNull()?.uppercaseChar()?.let { append(it) }
                        if (isEmpty()) append("U")
                    }
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (lastName.isNotEmpty()) "$firstName $lastName" else firstName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C2459)
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

            Spacer(modifier = Modifier.height(32.dp))

            // Informations personnelles
            Text(
                "Informations personnelles",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C2459),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column {
                    // Prénom
                    ListItem(
                        headlineContent = { Text("Prénom", fontSize = 13.sp, color = Color.Gray) },
                        supportingContent = { Text(firstName, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1C2459)) },
                        leadingContent = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1C2459)) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                    // Nom
                    ListItem(
                        headlineContent = { Text("Nom", fontSize = 13.sp, color = Color.Gray) },
                        supportingContent = { Text(if (lastName.isNotEmpty()) lastName else "Non renseigné", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1C2459)) },
                        leadingContent = { Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color(0xFF1C2459)) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                    // Email
                    ListItem(
                        headlineContent = { Text("Email", fontSize = 13.sp, color = Color.Gray) },
                        supportingContent = { Text(email, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1C2459)) },
                        leadingContent = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF1C2459)) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                    // Téléphone
                    ListItem(
                        headlineContent = { Text("Téléphone", fontSize = 13.sp, color = Color.Gray) },
                        supportingContent = { Text(phone, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1C2459)) },
                        leadingContent = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF1C2459)) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                    // ID Utilisateur
                    ListItem(
                        headlineContent = { Text("ID Utilisateur", fontSize = 13.sp, color = Color.Gray) },
                        supportingContent = { Text(userId, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1C2459)) },
                        leadingContent = { Icon(Icons.Default.Badge, contentDescription = null, tint = Color(0xFF1C2459)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Déconnexion
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Déconnexion", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
