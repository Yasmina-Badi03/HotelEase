package com.example.frontend.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.frontend.model.Hotel
import com.example.frontend.viewmodel.HotelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelListScreen(
    navController: NavHostController,
    viewModel: HotelViewModel,
    startTab: Int = 0
) {
    val hotels by viewModel.hotels.collectAsState()
    var selectedItem by remember { mutableIntStateOf(startTab) }
    var currentAuthScreen by remember { mutableStateOf("login") }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadHotels()
    }

    // Filtrer les hôtels par recherche
    val filteredHotels = hotels.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.city.contains(searchQuery, ignoreCase = true) ||
                it.country.contains(searchQuery, ignoreCase = true)
    }

    // Grouper par ville
    val hotelsByCity = filteredHotels.groupBy { it.city }

    Scaffold(
        containerColor = Color(0xFFFAFAFA),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Hotel",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color(0xFF1C2459)
                        )
                        Text(
                            "Ease",
                            fontWeight = FontWeight.Light,
                            fontSize = 24.sp,
                            color = Color(0xFF1C2459)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedItem == 0,
                    onClick = { selectedItem = 0 },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Découvrir") },
                    label = { Text("Découvrir") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1C2459),
                        selectedTextColor = Color(0xFF1C2459),
                        indicatorColor = Color(0xFFECF5FD)
                    )
                )
                NavigationBarItem(
                    selected = selectedItem == 1,
                    onClick = { selectedItem = 1 },
                    icon = { Icon(Icons.Filled.Book, contentDescription = "Réservations") },
                    label = { Text("Réservations") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1C2459),
                        selectedTextColor = Color(0xFF1C2459),
                        indicatorColor = Color(0xFFECF5FD)
                    )
                )
                NavigationBarItem(
                    selected = selectedItem == 2,
                    onClick = { selectedItem = 2 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Compte") },
                    label = { Text("Compte") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1C2459),
                        selectedTextColor = Color(0xFF1C2459),
                        indicatorColor = Color(0xFFECF5FD)
                    )
                )
            }
        }
    ) { padding ->
        when (selectedItem) {
            0 -> HotelDiscoverContent(
                hotels = filteredHotels,
                hotelsByCity = hotelsByCity,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onHotelClick = { hotelId ->
                    // 🆕 Navigation vers les détails
                    navController.navigate("hotel_details/$hotelId")
                },
                modifier = Modifier.padding(padding)
            )
            1 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.HourglassEmpty,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Gray
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Pas encore de réservations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C2459),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Connectez-vous à votre compte ou créez-en un pour commencer",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            currentAuthScreen = "login"
                            selectedItem = 2
                        },
                        modifier = Modifier.width(200.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1C2459)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Se connecter", color = Color.White)
                    }
                }
            }
            2 -> {
                when (currentAuthScreen) {
                    "login" -> LoginScreen(
                        onLoginSuccess = { role ->
                            when (role) {
                                "client" -> navController.navigate("client_root") {
                                    popUpTo("login") { inclusive = true }
                                }
                                "hotelier" -> navController.navigate("hotelier_root") {
                                    popUpTo("login") { inclusive = true }
                                }
                                "admin" -> navController.navigate("admin_root") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        },
                        onNavigateToRegister = { currentAuthScreen = "register" }
                    )
                    "register" -> RegisterScreen(
                        onRegisterSuccess = { role ->
                            when (role) {
                                "client" -> navController.navigate("client_root") {
                                    popUpTo("login") { inclusive = true }
                                }
                                "hotelier" -> navController.navigate("hotelier_root") {
                                    popUpTo("login") { inclusive = true }
                                }
                                "admin" -> navController.navigate("admin_root") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        },
                        onNavigateToLogin = { currentAuthScreen = "login" }
                    )
                }
            }
        }
    }
}


@Composable
fun HotelCard(
    hotel: Hotel,
    onHotelClick: (String) -> Unit
) {
    val allImages = listOfNotNull(hotel.mainImage) + hotel.images
    val imagesToShow = allImages.take(3)

    Card(
        modifier = Modifier
            .width(260.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clickable { },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Section Images (Grille / Mosaique, pas de scroll)
            if (imagesToShow.isNotEmpty()) {
                // Image principale
                Box {
                    AsyncImage(
                        model = imagesToShow[0],
                        contentDescription = hotel.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clickable { hotel.id?.let { onHotelClick(it) } },
                        contentScale = ContentScale.Crop
                    )

                    // Badge rating
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        color = Color.White,
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                "${hotel.rating}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Petites images en dessous
                if (imagesToShow.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp)
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        imagesToShow.drop(1).forEach { img ->
                            AsyncImage(
                                model = img,
                                contentDescription = null,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
                                    .clickable { hotel.id?.let { onHotelClick(it) } },
                                contentScale = ContentScale.Crop
                            )
                        }
                        // Remplissage si < 3 images
                        if (imagesToShow.size < 3) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(Color.Gray)
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = hotel.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C2459),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "${hotel.city}, ${hotel.country}",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.People,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = Color.Gray
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            "${hotel.reviewCount} avis",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    // Badge nombre d'images
                    if (allImages.size > 1) {
                        Surface(
                            color = Color(0xFFECF5FD),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Image,
                                    contentDescription = null,
                                    modifier = Modifier.size(10.dp),
                                    tint = Color(0xFF1C2459)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    "${allImages.size}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF1C2459)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Bouton Détails (déclenche navigation comme l'image)
                Button(
                    onClick = {
                        hotel.id?.let { onHotelClick(it) }
                    },
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1C2459)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        Icons.Default.MeetingRoom,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Détails", fontSize = 12.sp)
                }
            }
        }
    }
}