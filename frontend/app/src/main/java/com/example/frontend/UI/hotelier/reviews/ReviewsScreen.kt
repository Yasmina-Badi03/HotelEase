package com.example.frontend.ui.hotelier.reviews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.Hotel
import com.example.frontend.model.Review
import com.example.frontend.viewmodel.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
    val token = sharedPref.getString("jwt_token", null)

    // Init VMs
    val api = remember { RetrofitClient.instance.create(com.example.frontend.api.HotelApi::class.java) }
    val hotelViewModel: HotelierHotelViewModel = viewModel(
        factory = HotelierHotelViewModelFactory(api)
    )
    val reviewViewModel: ReviewViewModel = viewModel(
        factory = ReviewViewModelFactory(context)
    )

    // States
    val hotels by hotelViewModel.hotels.collectAsState()
    val reviews by reviewViewModel.reviews.collectAsState()
    val isLoading by reviewViewModel.isLoading.collectAsState()

    var selectedHotel by remember { mutableStateOf<Hotel?>(null) }
    var expanded by remember { mutableStateOf(false) }

    // Load hotels initially
    LaunchedEffect(token) {
        if (token != null) {
            hotelViewModel.loadMyHotels(token)
        }
    }

    // Load reviews when hotel selected
    LaunchedEffect(selectedHotel) {
        selectedHotel?.id?.let { hotelId ->
            reviewViewModel.getHotelReviews(hotelId)
        }
    }

    // Set default selected hotel if list loaded
    LaunchedEffect(hotels) {
        if (selectedHotel == null && hotels.isNotEmpty()) {
            selectedHotel = hotels.first()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Avis clients", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Hotel Selector
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedHotel?.name ?: "Sélectionner un hôtel",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Hôtel") },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    hotels.forEach { hotel ->
                        DropdownMenuItem(
                            text = { Text(hotel.name) },
                            onClick = {
                                selectedHotel = hotel
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Reviews List
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (reviews.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Aucun avis pour cet hôtel.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(reviews) { review ->
                        ReviewItem(review)
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewItem(review: Review) {
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val clientName = review.clientId?.let { "${it.firstName} ${it.lastName}" } ?: "Client inconnu"
                Text(
                    text = clientName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                
                // Date parsing (simple assumption for string date)
                // If it's ISO, we might need better parsing.
                // Assuming it works or display raw string if needed.
                // Actually date in Review model is String.
                // We'll display it as is or try to format if we knew the format.
                // Logic: display provided date string roughly.
                Text(
                    text = review.date.take(10), // Simple truncation for YYYY-MM-DD
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { index ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (index < review.rating) Color(0xFFFFC107) else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (!review.comment.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
