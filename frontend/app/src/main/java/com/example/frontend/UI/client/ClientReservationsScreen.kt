package com.example.frontend.ui.client

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.frontend.model.BookingWithDetails
import com.example.frontend.viewmodel.BookingViewModel
import com.example.frontend.viewmodel.BookingViewModelFactory
import com.example.frontend.viewmodel.ReviewViewModel
import com.example.frontend.viewmodel.ReviewViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientReservationsScreen(
    onSessionExpired: () -> Unit
) {
    val context = LocalContext.current

    val bookingViewModel: BookingViewModel = viewModel(
        factory = BookingViewModelFactory(context)
    )
    val reviewViewModel: ReviewViewModel = viewModel(
        factory = ReviewViewModelFactory(context)
    )

    val bookings by bookingViewModel.filteredBookings.collectAsState()
    val searchQuery by bookingViewModel.searchQuery.collectAsState()
    val selectedDate by bookingViewModel.selectedDate.collectAsState()
    val isLoading by bookingViewModel.isLoading.collectAsState()
    val errorMessage by bookingViewModel.errorMessage.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var selectedBooking by remember { mutableStateOf<BookingWithDetails?>(null) }
    var reviewBooking by remember { mutableStateOf<BookingWithDetails?>(null) }

    LaunchedEffect(Unit) {
        bookingViewModel.loadClientBookings()
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage == "Session expirée. Veuillez vous reconnecter") {
            onSessionExpired()
            bookingViewModel.clearMessages()
        }
    }

    // Modal Details
    selectedBooking?.let { booking ->
        BookingDetailsModal(
            booking = booking,
            onDismiss = { selectedBooking = null }
        )
    }

    // Modal Add Review
    reviewBooking?.let { booking ->
        AddReviewDialog(
            onDismiss = { reviewBooking = null },
            onSubmit = { rating, comment ->

                // ✅ 1️⃣ FERMER LE DIALOG IMMÉDIATEMENT
                reviewBooking = null

                booking.hotelId.id?.let { hotelId ->
                    reviewViewModel.addReview(hotelId, rating, comment) {

                        Toast.makeText(
                            context,
                            "Avis ajouté avec succès",
                            Toast.LENGTH_SHORT
                        ).show()

                        // ✅ 2️⃣ Rafraîchir les réservations
                        bookingViewModel.loadClientBookings()
                    }
                }
            }
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    bookingViewModel.setSelectedDate(datePickerState.selectedDateMillis)
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Annuler") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }


    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Text(
                    "Mes Réservations",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                // Barre de recherche et Filtre Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { bookingViewModel.setSearchQuery(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Ville...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { bookingViewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    IconButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedDate != null) MaterialTheme.colorScheme.primaryContainer 
                                else Color(0xFFF5F5F5)
                            )
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "Filtrer par date",
                            tint = if (selectedDate != null) MaterialTheme.colorScheme.primary 
                                   else Color.Gray
                        )
                    }

                    if (selectedDate != null) {
                        IconButton(onClick = { bookingViewModel.setSelectedDate(null) }) {
                            Icon(Icons.Default.FilterListOff, contentDescription = "Effacer date", tint = Color.Red)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(Modifier.fillMaxSize()) {
                if (bookings.isNotEmpty() || searchQuery.isNotEmpty() || selectedDate != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "${bookings.size} réservation${if (bookings.size != 1) "s" else ""} trouvée${if (bookings.size != 1) "s" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (selectedDate != null) {
                                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                Text(
                                    "Filtre date : ${sdf.format(Date(selectedDate!!))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                errorMessage?.let { msg ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = msg,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                if (!isLoading && bookings.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                if (searchQuery.isNotEmpty() || selectedDate != null) Icons.Default.SearchOff else Icons.Default.EventNote,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                if (searchQuery.isNotEmpty() || selectedDate != null) "Aucun résultat trouvé" else "Aucune réservation",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (searchQuery.isEmpty() && selectedDate == null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Commencez par réserver votre premier séjour !",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bookings) { booking ->
                        BookingCard(
                            booking = booking,
                            onDetailsClick = { selectedBooking = booking },
                            onAddReviewClick = { reviewBooking = booking }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingCard(
    booking: BookingWithDetails,
    onDetailsClick: () -> Unit,
    onAddReviewClick: () -> Unit
) {
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val isCompleted = booking.status.lowercase() == "completed"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.hotelName ?: "Hôtel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "${booking.city ?: ""}, ${booking.country ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                BookingStatusChip(status = booking.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "${dateFormatter.format(booking.startDate)} → ${dateFormatter.format(booking.endDate)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Prix total : ${booking.totalPrice} MAD",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Bouton Détails
                Button(
                    onClick = onDetailsClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Détails")
                }

                // Bouton Avis (visible si terminé)
                if (isCompleted) {
                    OutlinedButton(
                        onClick = onAddReviewClick,
                        modifier = Modifier
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Avis")
                    }
                }
            }
        }
    }
}

@Composable
fun BookingStatusChip(status: String) {
    val (backgroundColor, textColor, label) = when (status.lowercase()) {
        "confirmed" -> Triple(Color(0xFF4CAF50).copy(alpha = 0.1f), Color(0xFF4CAF50), "Confirmée")
        "pending" -> Triple(Color(0xFFFFA726).copy(alpha = 0.1f), Color(0xFFFFA726), "En attente")
        "cancelled" -> Triple(Color(0xFFEF5350).copy(alpha = 0.1f), Color(0xFFEF5350), "Annulée")
        "completed" -> Triple(Color(0xFF42A5F5).copy(alpha = 0.1f), Color(0xFF42A5F5), "Terminée")
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, status)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}