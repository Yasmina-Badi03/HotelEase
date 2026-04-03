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

/**
 * Écran de découverte des hôtels SANS bottom navigation
 * Utilisé quand l'utilisateur est connecté (dans ClientMainScreen)
 */
@Composable
fun HotelDiscoverOnlyScreen(
    navController: NavHostController,
    viewModel: HotelViewModel,
    userName: String
) {
    val hotels by viewModel.hotels.collectAsState()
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

    HotelDiscoverContent(
        hotels = filteredHotels,
        hotelsByCity = hotelsByCity,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        onHotelClick = { hotelId ->
            navController.navigate("hotel_details/$hotelId")
        },
        userName = userName
    )
}


@Composable
fun HotelDiscoverContent(
    hotels: List<Hotel>,
    hotelsByCity: Map<String, List<Hotel>>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onHotelClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    userName: String? = null // Made optional
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Barre de recherche
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Trouvez votre séjour idéal",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1C2459)
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "${hotels.size} hôtel${if (hotels.size > 1) "s" else ""} disponible${if (hotels.size > 1) "s" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Rechercher une ville, un hôtel...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Effacer")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        }

        // Message si aucun résultat
        if (hotels.isEmpty() && searchQuery.isNotEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Aucun résultat pour \"$searchQuery\"",
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        // Hôtels groupés par ville
        hotelsByCity.forEach { (city, cityHotels) ->
            item {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                city,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C2459)
                            )
                            Text(
                                "${cityHotels.size} hôtel${if (cityHotels.size > 1) "s" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(cityHotels) { hotel ->
                            HotelCard(
                                hotel = hotel,
                                onHotelClick = onHotelClick
                            )
                        }
                    }
                }
            }
        }
    }
}
