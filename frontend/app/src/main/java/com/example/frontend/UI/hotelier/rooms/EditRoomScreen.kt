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


// ==================== EDIT ROOM SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRoomScreen(
    navController: NavHostController,
    hotelId: String,
    roomId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
    val token = sharedPref.getString("jwt_token", null)

    val api = remember { RetrofitClient.instance.create(RoomApi::class.java) }
    val viewModel: RoomViewModel = viewModel(factory = RoomViewModelFactory(api))

    val rooms by viewModel.rooms.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(token) {
        if (token != null) {
            viewModel.loadRooms(token, hotelId)
        }
    }

    val room = rooms.find { it.id == roomId }

    var number by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("double") }
    var price by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("2") }
    var description by remember { mutableStateOf("") }
    var isAvailable by remember { mutableStateOf(true) }
    var newImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(room) {
        room?.let {
            number = it.number
            selectedType = it.type
            price = it.price.toString()
            capacity = it.capacity.toString()
            description = it.description ?: ""
            isAvailable = it.isAvailable
        }
    }

    val scrollState = rememberScrollState()
    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        newImageUris = uris.take(5)
    }

    val roomTypes = listOf(
        "simple" to "Chambre Simple", "double" to "Chambre Double", "twin" to "Chambre Twin",
        "triple" to "Chambre Triple", "suite" to "Suite", "with-view" to "Avec Vue"
    )

    if (room == null && !loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Error, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(16.dp))
                Text("Chambre non trouvée", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBack) { Text("Retour") }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Modifier la chambre", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(scrollState).padding(16.dp)) {
            if (room != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFECF5FD))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Modification de la chambre n°${room.number}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text(getRoomTypeLabel(room.type), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            error?.let {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(12.dp))
                        Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Numéro de chambre *") },
                leadingIcon = { Icon(Icons.Default.MeetingRoom, null) }, modifier = Modifier.fillMaxWidth(), enabled = !loading,
                shape = RoundedCornerShape(12.dp), singleLine = true)
            Spacer(Modifier.height(12.dp))

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = roomTypes.find { it.first == selectedType }?.second ?: "Chambre Double",
                    onValueChange = {}, readOnly = true, label = { Text("Type de chambre *") },
                    leadingIcon = { Icon(Icons.Default.Category, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(), enabled = !loading, shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    roomTypes.forEach { (value, label) ->
                        DropdownMenuItem(text = { Text(label) }, onClick = { selectedType = value; expanded = false })
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = price, onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) price = it },
                label = { Text("Prix par nuit (MAD) *") }, leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
                modifier = Modifier.fillMaxWidth(), enabled = !loading, shape = RoundedCornerShape(12.dp), singleLine = true)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = capacity, onValueChange = { if (it.isEmpty() || (it.toIntOrNull() != null && it.toInt() in 1..4)) capacity = it },
                label = { Text("Capacité (1-4 personnes) *") }, leadingIcon = { Icon(Icons.Default.People, null) },
                modifier = Modifier.fillMaxWidth(), enabled = !loading, shape = RoundedCornerShape(12.dp), singleLine = true)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = description, onValueChange = { if (it.length <= 200) description = it },
                label = { Text("Description (${description.length}/200)") }, leadingIcon = { Icon(Icons.Default.Description, null) },
                modifier = Modifier.fillMaxWidth(), enabled = !loading, shape = RoundedCornerShape(12.dp), minLines = 3, maxLines = 5)
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Chambre disponible", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = isAvailable, onCheckedChange = { isAvailable = it }, enabled = !loading)
            }

            Spacer(Modifier.height(24.dp))
            Text("Ajouter de nouvelles images", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))

            OutlinedButton(onClick = { imagePickerLauncher.launch("image/*") }, modifier = Modifier.fillMaxWidth(), enabled = !loading,
                shape = RoundedCornerShape(8.dp)) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ajouter des images (${newImageUris.size} sélectionnées)")
            }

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
                            viewModel.updateRoom(
                                context = context, token = token, hotelId = hotelId, roomId = roomId,
                                number = number, type = selectedType, price = price.toDouble(),
                                capacity = capacity.toIntOrNull() ?: 2, description = description.ifEmpty { null },
                                isAvailable = isAvailable, newImageUris = newImageUris, keepExistingImages = true,
                                onSuccess = onBack, onError = {}
                            )
                        }
                    },
                    modifier = Modifier.weight(1f), enabled = !loading && number.isNotEmpty() && price.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C2459))
                ) {
                    if (loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mettre à jour")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}