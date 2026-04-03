package com.example.frontend.ui.hotelier.rooms

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.frontend.api.RetrofitClient
import com.example.frontend.api.RoomApi
import com.example.frontend.viewmodel.RoomViewModel
import com.example.frontend.viewmodel.RoomViewModelFactory

// ==================== ADD ROOM SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRoomScreen(
    navController: NavHostController,
    hotelId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
    val token = sharedPref.getString("jwt_token", null)

    val api = remember { RetrofitClient.instance.create(RoomApi::class.java) }
    val viewModel: RoomViewModel = viewModel(factory = RoomViewModelFactory(api))

    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    var number by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("double") }
    var price by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("2") }
    var description by remember { mutableStateOf("") }
    var imageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var expanded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        imageUris = uris.take(5)
    }

    val roomTypes = listOf(
        "simple" to "Chambre Simple",
        "double" to "Chambre Double",
        "twin" to "Chambre Twin",
        "triple" to "Chambre Triple",
        "suite" to "Suite",
        "with-view" to "Avec Vue"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajouter une chambre", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(scrollState).padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECF5FD))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AddBusiness, contentDescription = null, modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Remplissez les informations de la chambre", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(24.dp))

            error?.let {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(12.dp))
                        Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = number,
                onValueChange = { number = it },
                label = { Text("Numéro de chambre *") },
                leadingIcon = { Icon(Icons.Default.MeetingRoom, null) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = roomTypes.find { it.first == selectedType }?.second ?: "Chambre Double",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Type de chambre *") },
                    leadingIcon = { Icon(Icons.Default.Category, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    enabled = !loading,
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    roomTypes.forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                selectedType = value
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = price,
                onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) price = it },
                label = { Text("Prix par nuit (MAD) *") },
                leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = capacity,
                onValueChange = { if (it.isEmpty() || (it.toIntOrNull() != null && it.toInt() in 1..4)) capacity = it },
                label = { Text("Capacité (1-4 personnes) *") },
                leadingIcon = { Icon(Icons.Default.People, null) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 200) description = it },
                label = { Text("Description (${description.length}/200)") },
                leadingIcon = { Icon(Icons.Default.Description, null) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                shape = RoundedCornerShape(12.dp),
                minLines = 3,
                maxLines = 5
            )

            Spacer(Modifier.height(24.dp))

            Text("Images de la chambre", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Ajoutez jusqu'à 5 images", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (imageUris.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            imageUris.chunked(3).forEach { rowImages ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowImages.forEach { uri ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            AsyncImage(
                                                model = uri,
                                                contentDescription = "Image chambre",
                                                modifier = Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            IconButton(
                                                onClick = { imageUris = imageUris.filter { it != uri } },
                                                modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
                                            ) {
                                                Surface(color = MaterialTheme.colorScheme.error, shape = RoundedCornerShape(50)) {
                                                    Icon(Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White,
                                                        modifier = Modifier.padding(2.dp).size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                    repeat(3 - rowImages.size) { Spacer(modifier = Modifier.weight(1f)) }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    if (imageUris.size < 5) {
                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !loading,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ajouter des images (${5 - imageUris.size} restantes)")
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("* Champs obligatoires", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f), enabled = !loading, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Close, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Annuler")
                }

                Button(
                    onClick = {
                        if (token != null && number.isNotEmpty() && price.isNotEmpty()) {
                            viewModel.addRoom(
                                context = context,
                                token = token,
                                hotelId = hotelId,
                                number = number,
                                type = selectedType,
                                price = price.toDouble(),
                                capacity = capacity.toIntOrNull() ?: 2,
                                description = description.ifEmpty { null },
                                imageUris = imageUris,
                                onSuccess = onBack,
                                onError = {}
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !loading && number.isNotEmpty() && price.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C2459))
                ) {
                    if (loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Ajouter")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
