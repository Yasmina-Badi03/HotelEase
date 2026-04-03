package com.example.frontend.ui.hotelier

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.frontend.model.HotelierBooking
import com.example.frontend.viewmodel.BookingViewModel
import com.example.frontend.viewmodel.BookingViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelierReservationsScreen(
    onSessionExpired: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: BookingViewModel = viewModel(
        factory = BookingViewModelFactory(context)
    )

    val bookings by viewModel.filteredHotelierBookings.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var selectedBooking by remember { mutableStateOf<HotelierBooking?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadHotelierBookings()
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage == "Session expirée") {
            onSessionExpired()
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setSelectedDate(datePickerState.selectedDateMillis)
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
            Column {
                TopAppBar(
                    title = { Text("Gestion des Réservations", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFE3F2FD),
                        titleContentColor = Color(0xFF1565C0)
                    )
                )
                
                // Barre de recherche et Filtre Date (Hôtelier)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE3F2FD))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Ville...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color(0xFF1565C0)
                        )
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    IconButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedDate != null) Color(0xFF1565C0)
                                else Color.White
                            )
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "Filtrer par date",
                            tint = if (selectedDate != null) Color.White else Color.Gray
                        )
                    }

                    if (selectedDate != null) {
                        IconButton(onClick = { viewModel.setSelectedDate(null) }) {
                            Icon(Icons.Default.FilterListOff, contentDescription = "Effacer date", tint = Color.Red)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                // Messages
                if (successMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = successMessage!!,
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.padding(16.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    LaunchedEffect(successMessage) {
                        kotlinx.coroutines.delay(3000)
                        viewModel.clearMessages()
                    }
                }

                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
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
                                tint = Color.Gray
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                if (searchQuery.isNotEmpty() || selectedDate != null) "Aucune réservation trouvée" else "Pas de réservations",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Gray
                            )
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(bookings) { booking ->
                        HotelierBookingCard(
                            booking = booking,
                            onClick = { selectedBooking = booking }
                        )
                    }
                }
            }
        }
    }

    // --- MODAL DETAILS ---
    if (selectedBooking != null) {
        BookingDetailsDialog(
            booking = selectedBooking!!,
            onDismiss = { selectedBooking = null },
            onUpdateStatus = { status ->
                viewModel.updateBookingStatus(selectedBooking!!.id, status)
                selectedBooking = null // Close modal after action
            }
        )
    }
}

@Composable
fun HotelierBookingCard(
    booking: HotelierBooking,
    onClick: () -> Unit
) {
    val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status Indicator (Left Bar)
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(80.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(getStatusColor(booking.status))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = booking.hotel.name ?: "Hôtel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "${booking.client.firstName} ${booking.client.lastName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${dateFormatter.format(booking.startDate)} - ${dateFormatter.format(booking.endDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            // Price & Status Badge
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${booking.totalPrice} MAD",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                StatusBadge(booking.status)
            }
        }
    }
}

@Composable
fun BookingDetailsDialog(
    booking: HotelierBooking,
    onDismiss: () -> Unit,
    onUpdateStatus: (String) -> Unit
) {
    val dateFormatter = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Détails de la réservation",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }
                Divider(color = Color.LightGray, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(16.dp))

                // Informations
                DetailRow(Icons.Default.Apartment, "Hôtel", booking.hotel.name)
                DetailRow(Icons.Default.Hotel, "Chambre", "${booking.room.number} (${booking.room.type})")
                DetailRow(Icons.Default.Person, "Client", "${booking.client.firstName} ${booking.client.lastName}")
                DetailRow(Icons.Default.Email, "Email", booking.client.email)
                DetailRow(Icons.Default.Phone, "Téléphone", booking.client.phone ?: "Non fourni")
                DetailRow(Icons.Default.Group, "Invités", "${booking.numberOfGuests} personnes")
                DetailRow(Icons.Default.Nightlight, "Nuits", "${booking.numberOfNights} nuits")
                DetailRow(Icons.Default.DateRange, "Arrivée", dateFormatter.format(booking.startDate))
                DetailRow(Icons.Default.DateRange, "Départ", dateFormatter.format(booking.endDate))
                DetailRow(Icons.Default.Payments, "Prix Total", "${booking.totalPrice} MAD")

                Spacer(modifier = Modifier.height(24.dp))

                // Actions
                if (booking.status == "pending") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Button(
                            onClick = { onUpdateStatus("cancelled") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE), contentColor = Color.Red),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Refuser")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                            onClick = { onUpdateStatus("confirmed") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9), contentColor = Color(0xFF2E7D32)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Confirmer")
                        }
                    }
                } else if (booking.status == "confirmed") {
                    Button(
                        onClick = { onUpdateStatus("cancelled") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE), contentColor = Color.Red),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Annuler la réservation")
                    }
                } else {
                    Text(
                        "Cette réservation est ${booking.status}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(text = value ?: "N/A", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (color, text) = when (status) {
        "confirmed" -> Color(0xFF4CAF50) to "Confirmé"
        "pending" -> Color(0xFFFFA726) to "En attente"
        "cancelled" -> Color(0xFFEF5350) to "Annulé"
        "completed" -> Color(0xFF42A5F5) to "Terminé"
        else -> Color.Gray to status
    }

    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

fun getStatusColor(status: String): Color {
    return when (status) {
        "confirmed" -> Color(0xFF4CAF50)
        "pending" -> Color(0xFFFFA726)
        "cancelled" -> Color(0xFFEF5350)
        "completed" -> Color(0xFF42A5F5)
        else -> Color.Gray
    }
}
