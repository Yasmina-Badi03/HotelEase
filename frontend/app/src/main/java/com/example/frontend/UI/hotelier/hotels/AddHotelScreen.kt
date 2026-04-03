package com.example.frontend.ui.hotelier.hotels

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
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.frontend.viewmodel.HotelierHotelViewModel
import com.example.frontend.utils.FileUtils
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHotelScreen(
    navController: NavHostController,
    viewModel: HotelierHotelViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
    val token = sharedPref.getString("jwt_token", null)
    val ownerId = sharedPref.getString("user_id", null)

    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var mainImageUri by remember { mutableStateOf<Uri?>(null) }
    var secondaryImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var selectedAmenities by remember { mutableStateOf(setOf<String>()) }

    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    // Launchers
    val mainImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> mainImageUri = uri }

    val secondaryImagesPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> -> secondaryImageUris = uris.take(9) }

    // Équipements
    val availableAmenities = listOf(
        "wifi" to "WiFi",
        "pool" to "Piscine",
        "gym" to "Salle de sport",
        "spa" to "Spa",
        "restaurant" to "Restaurant",
        "bar" to "Bar",
        "parking" to "Parking",
        "pet-friendly" to "Animaux acceptés"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajouter un hôtel", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECF5FD))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AddBusiness, null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Remplissez les informations de votre hôtel", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(24.dp))

            // Erreurs
            error?.let {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(12.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Informations générales
            Text("Informations générales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom de l'hôtel *") }, leadingIcon = { Icon(Icons.Default.Hotel, null) }, modifier = Modifier.fillMaxWidth(), enabled = !loading, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Adresse *") }, leadingIcon = { Icon(Icons.Default.LocationOn, null) }, modifier = Modifier.fillMaxWidth(), enabled = !loading, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Ville *") }, leadingIcon = { Icon(Icons.Default.LocationCity, null) }, modifier = Modifier.fillMaxWidth(), enabled = !loading, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Pays *") }, leadingIcon = { Icon(Icons.Default.Public, null) }, modifier = Modifier.fillMaxWidth(), enabled = !loading, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, leadingIcon = { Icon(Icons.Default.Description, null) }, modifier = Modifier.fillMaxWidth(), enabled = !loading, shape = RoundedCornerShape(12.dp), minLines = 3, maxLines = 5)

            Spacer(Modifier.height(24.dp))

            // Images
            Text("Images de l'hôtel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Ajoutez jusqu'à 10 images (1 principale + 9 secondaires)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            // Image principale
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Image, null, tint = Color(0xFF1C2459))
                        Spacer(Modifier.width(8.dp))
                        Text("Image principale *", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (mainImageUri != null) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = mainImageUri,
                                contentDescription = "Image principale",
                                modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { mainImageUri = null },
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                            ) {
                                Surface(color = MaterialTheme.colorScheme.error, shape = RoundedCornerShape(50)) {
                                    Icon(Icons.Default.Close, "Supprimer", tint = Color.White, modifier = Modifier.padding(4.dp))
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { mainImagePickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !loading,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Choisir l'image principale")
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Images secondaires
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PhotoLibrary, null, tint = Color(0xFF1C2459))
                            Spacer(Modifier.width(8.dp))
                            Text("Images secondaires", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                        Text("${secondaryImageUris.size}/9", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (secondaryImageUris.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            secondaryImageUris.chunked(3).forEach { rowImages ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowImages.forEach { uri ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            AsyncImage(
                                                model = uri,
                                                contentDescription = "Image secondaire",
                                                modifier = Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            IconButton(
                                                onClick = { secondaryImageUris = secondaryImageUris.filter { it != uri } },
                                                modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
                                            ) {
                                                Surface(color = MaterialTheme.colorScheme.error, shape = RoundedCornerShape(50)) {
                                                    Icon(Icons.Default.Close, "Supprimer", tint = Color.White, modifier = Modifier.padding(2.dp).size(16.dp))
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
                    if (secondaryImageUris.size < 9) {
                        OutlinedButton(
                            onClick = { secondaryImagesPickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !loading,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ajouter des images (${9 - secondaryImageUris.size} restantes)")
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Équipements
            Text("Équipements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    availableAmenities.chunked(2).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (key, label) ->
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = selectedAmenities.contains(key),
                                        onCheckedChange = { checked ->
                                            selectedAmenities = if (checked) selectedAmenities + key else selectedAmenities - key
                                        },
                                        enabled = !loading
                                    )
                                    Text(label, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                        if (row != availableAmenities.chunked(2).last()) Spacer(Modifier.height(8.dp))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("* Champs obligatoires", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))

            // Boutons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                    enabled = !loading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Close, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Annuler")
                }

                Button(
                    onClick = {
                        // ✅ Validation
                        if (token == null) {
                            error = "Session expirée. Veuillez vous reconnecter."
                            return@Button
                        }
                        if (ownerId == null) {
                            error = "Erreur interne : identifiant utilisateur manquant."
                            return@Button
                        }
                        if (name.isBlank() || address.isBlank() || city.isBlank() || country.isBlank()) {
                            error = "Veuillez remplir tous les champs obligatoires"
                            return@Button
                        }
                        if (mainImageUri == null) {
                            error = "Veuillez sélectionner une image principale"
                            return@Button
                        }

                        loading = true
                        error = null

                        // ✅ Préparer les fichiers
                        val mainFile = mainImageUri?.let { FileUtils.getFileFromUri(context, it) }
                        val secondaryFiles = secondaryImageUris.mapNotNull { FileUtils.getFileFromUri(context, it) }

                        // ✅ Préparer les parties multipart
                        val imageParts = buildList<MultipartBody.Part> {
                            mainFile?.let { file ->
                                add(MultipartBody.Part.createFormData("images", file.name, file.asRequestBody("image/*".toMediaTypeOrNull())))
                            }
                            secondaryFiles.forEach { file ->
                                add(MultipartBody.Part.createFormData("images", file.name, file.asRequestBody("image/*".toMediaTypeOrNull())))
                            }
                        }

                        // ✅ Préparer amenities
                        val amenitiesJson = selectedAmenities.joinToString(prefix = "[\"", postfix = "\"]", separator = "\",\"")
                        val amenitiesBody = amenitiesJson.toRequestBody("text/plain".toMediaTypeOrNull())

                        // ✅ Appel corrigé → token en 1ᵉʳ, amenities, List<Part>, pas de ownerId
                        viewModel.addHotel(
                            token = token,
                            name = name,
                            address = address,
                            city = city,
                            country = country,
                            description = description,
                            amenities = amenitiesBody,
                            images = imageParts,
                            onSuccess = {
                                loading = false
                                navController.popBackStack()
                            },
                            onError = { msg ->
                                loading = false
                                error = msg
                            }
                        )
                    },
                    enabled = !loading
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