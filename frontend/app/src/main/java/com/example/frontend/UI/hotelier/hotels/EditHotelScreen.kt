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
import com.example.frontend.model.Hotel
import com.example.frontend.utils.FileUtils
import com.example.frontend.viewmodel.HotelierHotelViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHotelScreen(
    navController: NavHostController,
    viewModel: HotelierHotelViewModel,
    hotel: Hotel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
    val token = sharedPref.getString("jwt_token", null)

    /* -------------------- Champs pré-remplis -------------------- */

    var name by remember(hotel) { mutableStateOf(hotel.name) }
    var address by remember(hotel) { mutableStateOf(hotel.address) }
    var city by remember(hotel) { mutableStateOf(hotel.city) }
    var country by remember(hotel) { mutableStateOf(hotel.country) }
    var description by remember(hotel) { mutableStateOf(hotel.description ?: "") }

    var selectedAmenities by remember(hotel) {
        mutableStateOf(hotel.amenities.toSet())
    }

    /* -------------------- Images -------------------- */

    // Images EXISTANTES (URL)
    var existingMainImage by remember { mutableStateOf(hotel.mainImage) }
    var existingSecondaryImages by remember { mutableStateOf(hotel.images) }

    // Nouvelles images (Uri)
    var newMainImageUri by remember { mutableStateOf<Uri?>(null) }
    var newSecondaryImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    /* -------------------- UI state -------------------- */

    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    /* -------------------- Pickers -------------------- */

    val mainImagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> newMainImageUri = uri }

    val secondaryImagesPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        newSecondaryImageUris = uris.take(9)
    }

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

    /* -------------------- UI -------------------- */

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Modifier l’hôtel", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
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

            /* ---------- Erreur ---------- */
            error?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null)
                        Spacer(Modifier.width(8.dp))
                        Text(it)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            /* ---------- Infos générales ---------- */

            Text("Informations générales", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(name, { name = it }, label = { Text("Nom *") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(address, { address = it }, label = { Text("Adresse *") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(city, { city = it }, label = { Text("Ville *") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(country, { country = it }, label = { Text("Pays *") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                description,
                { description = it },
                label = { Text("Description") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            /* ---------- Image principale ---------- */

            Text("Image principale", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            AsyncImage(
                model = newMainImageUri ?: existingMainImage,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { mainImagePicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Changer l’image principale")
            }

            Spacer(Modifier.height(24.dp))

            /* ---------- Images secondaires ---------- */

            Text("Images secondaires", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            (existingSecondaryImages + newSecondaryImageUris).chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { img ->
                        AsyncImage(
                            model = img,
                            contentDescription = null,
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            OutlinedButton(
                onClick = { secondaryImagesPicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ajouter / remplacer des images")
            }

            Spacer(Modifier.height(24.dp))

            /* ---------- Équipements ---------- */

            Text("Équipements", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            availableAmenities.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { (key, label) ->
                        Row(
                            Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selectedAmenities.contains(key),
                                onCheckedChange = {
                                    selectedAmenities =
                                        if (it) selectedAmenities + key else selectedAmenities - key
                                }
                            )
                            Text(label)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            /* ---------- Boutons ---------- */

            Button(
                onClick = {
                    if (token == null) {
                        error = "Session expirée"
                        return@Button
                    }

                    loading = true
                    error = null

                    val imageParts = mutableListOf<MultipartBody.Part>()

                    newMainImageUri?.let {
                        FileUtils.getFileFromUri(context, it)?.let { file ->
                            imageParts.add(
                                MultipartBody.Part.createFormData(
                                    "images",
                                    file.name,
                                    file.asRequestBody("image/*".toMediaTypeOrNull())
                                )
                            )
                        }
                    }

                    newSecondaryImageUris.forEach {
                        FileUtils.getFileFromUri(context, it)?.let { file ->
                            imageParts.add(
                                MultipartBody.Part.createFormData(
                                    "images",
                                    file.name,
                                    file.asRequestBody("image/*".toMediaTypeOrNull())
                                )
                            )
                        }
                    }

                    val amenitiesBody = selectedAmenities.joinToString(
                        prefix = "[\"",
                        postfix = "\"]",
                        separator = "\",\""
                    ).toRequestBody("text/plain".toMediaTypeOrNull())

                    viewModel.updateHotel(
                        token = token,
                        hotelId = hotel.id ?: return@Button,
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
                        onError = {
                            loading = false
                            error = it
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading
            ) {
                if (loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Enregistrer les modifications")
                }
            }
        }
    }
}
