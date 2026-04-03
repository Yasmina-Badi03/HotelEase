package com.example.frontend.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.Hotel
import com.example.frontend.model.Room
import com.example.frontend.viewmodel.RoomViewModel
import com.example.frontend.viewmodel.RoomViewModelFactory
import com.example.frontend.viewmodel.ReviewViewModel
import com.example.frontend.viewmodel.ReviewViewModelFactory
import com.example.frontend.model.Review
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelDetailsScreen(
    navController: NavHostController,
    hotel: Hotel
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
    val token = sharedPref.getString("jwt_token", null)
    val isLoggedIn = !token.isNullOrBlank()

    val api = remember { RetrofitClient.roomApi }
    val roomViewModel: RoomViewModel = viewModel(factory = RoomViewModelFactory(api))
    val reviewViewModel: ReviewViewModel = viewModel(factory = ReviewViewModelFactory(context))

    val rooms by roomViewModel.rooms.collectAsState()
    val loadingRooms by roomViewModel.loading.collectAsState()
    val errorRooms by roomViewModel.error.collectAsState()

    val reviews by reviewViewModel.reviews.collectAsState()
    val loadingReviews by reviewViewModel.isLoading.collectAsState()
    val errorReviews by reviewViewModel.error.collectAsState()

    var currentImageIndex by remember { mutableIntStateOf(0) }
    val allImages = listOfNotNull(hotel.mainImage) + hotel.images

    var selectedRoomId by remember { mutableStateOf<String?>(null) }
    var showLoginDialog by remember { mutableStateOf(false) }

    LaunchedEffect(hotel.id) {
        if (hotel.id == null) {
            Log.e("HotelDetails", "❌ hotel.id est NULL!")
            return@LaunchedEffect
        }
        Log.d("HotelDetails", "📍 Chargement chambres et avis pour hotelId: ${hotel.id}")
        roomViewModel.loadPublicRooms(hotel.id)
        reviewViewModel.getHotelReviews(hotel.id)
    }

    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            icon = {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color(0xFF1C2459),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    "Connexion requise",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C2459)
                )
            },
            text = {
                Text(
                    "Vous devez être connecté pour effectuer une réservation.",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLoginDialog = false
                        navController.navigate("hotel_list_screen?tab=2") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1C2459)
                    )
                ) {
                    Text("Se connecter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginDialog = false }) {
                    Text("Annuler", color = Color.Gray)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails de l'hôtel") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            if (!loadingRooms && rooms.isNotEmpty()) {
                Surface(
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        if (selectedRoomId != null) {
                            val selectedRoom = rooms.find { it.id == selectedRoomId }
                            selectedRoom?.let { room ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "Chambre n°${room.number}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF1C2459)
                                        )
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                "${room.price.toInt()}",
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1C2459)
                                            )
                                            Text(
                                                " MAD/nuit",
                                                fontSize = 14.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (isLoggedIn) {
                                                // ✅ Passer seulement les IDs et données simples
                                                val hotelId = hotel.id ?: return@Button
                                                val roomId = room.id ?: return@Button

                                                // Construire l'URL avec les paramètres
                                                navController.navigate(
                                                    "date_selection/$hotelId/$roomId?" +
                                                            "hotelName=${hotel.name}&" +
                                                            "roomNumber=${room.number}&" +
                                                            "roomType=${room.type}&" +
                                                            "roomPrice=${room.price}&" +
                                                            "roomCapacity=${room.capacity}"
                                                )
                                            } else {
                                                navController.navigate("hotel_list_screen?tab=2") {
                                                    popUpTo(0) { inclusive = true }
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF1C2459)
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(
                                            if (isLoggedIn) Icons.Default.CalendarToday else Icons.Default.Login,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            if (isLoggedIn) "Réserver" else "Se connecter",
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = { /* Rien */ },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = Color.LightGray
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Sélectionnez une chambre", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Grille d'images (Pas de scroll horizontal, pas une seule image)
            item {
                if (allImages.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)
                    ) {
                        // Grande image principale
                        AsyncImage(
                            model = allImages[0],
                            contentDescription = hotel.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(Modifier.height(4.dp))

                        // Grille pour les autres images
                        if (allImages.size > 1) {
                            val otherImages = allImages.drop(1)
                            val chunkedImages = otherImages.chunked(3) // 3 par ligne

                            chunkedImages.forEach { rowImages ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    rowImages.forEach { img ->
                                        AsyncImage(
                                            model = img,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(4.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    // Remplir l'espace vide si la ligne n'est pas pleine
                                    repeat(3 - rowImages.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Informations de l'hôtel
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        hotel.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C2459)
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${hotel.address}, ${hotel.city}, ${hotel.country}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFFFFF8E1),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "${hotel.rating}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Text(
                            "${hotel.reviewCount} avis",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }

                    hotel.description?.let {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "À propos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }

                    if (hotel.amenities.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Équipements",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(hotel.amenities) { amenity ->
                                Surface(
                                    color = Color(0xFFECF5FD),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            getAmenityIcon(amenity),
                                            contentDescription = null,
                                            tint = Color(0xFF1C2459),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            getAmenityLabel(amenity),
                                            fontSize = 13.sp,
                                            color = Color(0xFF1C2459)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                Text(
                    "Chambres",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C2459),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(16.dp))
            }

            if (loadingRooms) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            errorRooms?.let {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Erreur de chargement",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            if (!loadingRooms && rooms.isEmpty() && errorRooms == null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.BedroomParent,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Aucune chambre disponible",
                                textAlign = TextAlign.Center,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            items(rooms) { room ->
                RoomCardSelectable(
                    room = room,
                    isSelected = selectedRoomId == room.id,
                    onSelect = {
                        selectedRoomId = if (selectedRoomId == room.id) null else room.id
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // --- SECTION AVIS DES CLIENTS ---
            item {
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                Text(
                    "Avis des clients",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C2459),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(16.dp))
            }

            if (loadingReviews) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    }
                }
            } else if (errorReviews != null) {
                item {
                    Text(
                        text = "Impossible de charger les avis",
                        modifier = Modifier.padding(16.dp),
                        color = Color.Red
                    )
                }
            } else if (reviews.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.RateReview, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Aucun avis pour le moment", color = Color.Gray)
                    }
                }
            } else {
                items(reviews) { review ->
                    ReviewItem(review = review)
                }
            }

            item {
                Spacer(Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun RoomCardSelectable(
    room: Room,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentRoomImageIndex by remember { mutableIntStateOf(0) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, Color(0xFF1C2459), RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFECF5FD) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (room.images.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    AsyncImage(
                        model = room.images[currentRoomImageIndex],
                        contentDescription = "Chambre ${room.number}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )

                    if (room.images.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            room.images.forEachIndexed { index, _ ->
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (index == currentRoomImageIndex) Color.White
                                            else Color.White.copy(alpha = 0.5f)
                                        )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center)
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    currentRoomImageIndex = if (currentRoomImageIndex > 0)
                                        currentRoomImageIndex - 1
                                    else room.images.size - 1
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.9f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ChevronLeft,
                                        contentDescription = "Précédent",
                                        modifier = Modifier.padding(4.dp),
                                        tint = Color(0xFF1C2459)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    currentRoomImageIndex = (currentRoomImageIndex + 1) % room.images.size
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.9f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = "Suivant",
                                        modifier = Modifier.padding(4.dp),
                                        tint = Color(0xFF1C2459)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF5F5F5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Bed,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = Color.Gray
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Chambre n°${room.number}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C2459)
                    )
                    Text(
                        getRoomTypeLabel(room.type),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                if (isSelected) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Sélectionné",
                        tint = Color(0xFF1C2459),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.People,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.Gray
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${room.capacity} pers.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                if (room.images.size > 1) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.Gray
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "${room.images.size} photos",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            room.description?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    it,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 2
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${room.price.toInt()}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C2459)
                )
                Text(
                    " MAD",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
                Text(
                    " / nuit",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ReviewItem(review: Review) {
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val dateStr = try {
        // Supposons que review.date est une chaîne ISO ou un format lisible
        // Si c'est un format Mongo ISO, on peut tenter de le parser
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(review.date.substring(0, 10))
        dateFormatter.format(date!!)
    } catch (e: Exception) {
        review.date
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = Color(0xFF1C2459).copy(alpha = 0.1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Color(0xFF1C2459)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${review.clientId?.firstName ?: "Client"} ${review.clientId?.lastName ?: ""}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1C2459)
                        )
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${review.rating.toInt()}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = review.comment ?: "Pas de commentaire",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray
            )
        }
    }
}

fun getRoomTypeLabel(type: String): String = when (type) {
    "simple" -> "Chambre Simple"
    "double" -> "Chambre Double"
    "twin" -> "Chambre Twin"
    "triple" -> "Chambre Triple"
    "suite" -> "Suite"
    "with-view" -> "Avec Vue"
    else -> type.replaceFirstChar { it.uppercase() }
}

fun getAmenityIcon(amenity: String) = when (amenity) {
    "wifi" -> Icons.Default.Wifi
    "pool" -> Icons.Default.Pool
    "gym" -> Icons.Default.FitnessCenter
    "spa" -> Icons.Default.Spa
    "restaurant" -> Icons.Default.Restaurant
    "bar" -> Icons.Default.LocalBar
    "parking" -> Icons.Default.LocalParking
    "pet-friendly" -> Icons.Default.Pets
    else -> Icons.Default.CheckCircle
}

fun getAmenityLabel(amenity: String) = when (amenity) {
    "wifi" -> "WiFi"
    "pool" -> "Piscine"
    "gym" -> "Salle de sport"
    "spa" -> "Spa"
    "restaurant" -> "Restaurant"
    "bar" -> "Bar"
    "parking" -> "Parking"
    "pet-friendly" -> "Animaux acceptés"
    else -> amenity
}