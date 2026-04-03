package com.example.frontend.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.frontend.viewmodel.BookingViewModel
import com.example.frontend.viewmodel.BookingViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

private val PrimaryBlue = Color(0xFF1E3A8A)
private val BackgroundGray = Color(0xFFF8FAFC)
private val CardBackground = Color.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSelectionScreen(
    navController: NavHostController,
    hotelId: String,
    roomId: String,
    hotelName: String,
    roomNumber: String,
    roomType: String,
    roomPrice: Float,
    roomCapacity: Int
) {
    val context = LocalContext.current
    val viewModel: BookingViewModel = viewModel(
        factory = BookingViewModelFactory(context)
    )

    var startDate by remember { mutableStateOf<Date?>(null) }
    var endDate by remember { mutableStateOf<Date?>(null) }
    var numberOfGuests by remember { mutableIntStateOf(1) }

    val isLoading by viewModel.isLoading.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale("fr"))

    val numberOfNights = if (startDate != null && endDate != null) {
        val diff = endDate!!.time - startDate!!.time
        (diff / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(1)
    } else 0

    val totalPrice = numberOfNights * roomPrice

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            navController.navigate("booking_confirmation") {
                popUpTo("client_home") { inclusive = false }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundGray)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = PrimaryBlue,
                shadowElevation = 4.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Retour",
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Réservation",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                hotelName,
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Bed,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(
                                    "Chambre n°$roomNumber",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    getRoomTypeLabel(roomType),
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    "${roomPrice.toInt()} MAD/nuit • $roomCapacity pers. max",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    "Dates de séjour",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DateCard(
                        label = "Arrivée",
                        date = startDate,
                        dateFormatter = dateFormatter,
                        onClick = {
                            showDatePicker(context, startDate) { selected ->
                                startDate = selected
                                endDate = null
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )

                    DateCard(
                        label = "Départ",
                        date = endDate,
                        dateFormatter = dateFormatter,
                        onClick = {
                            if (startDate != null) {
                                showDatePicker(context, startDate) { selected ->
                                    endDate = selected
                                }
                            }
                        },
                        enabled = startDate != null,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    "Nombre de voyageurs",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(Modifier.height(16.dp))

                Surface(
                    color = CardBackground,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.People,
                                contentDescription = null,
                                tint = PrimaryBlue
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "$numberOfGuests voyageur${if (numberOfGuests > 1) "s" else ""}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Maximum: $roomCapacity",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Row {
                            IconButton(
                                onClick = { if (numberOfGuests > 1) numberOfGuests-- },
                                enabled = numberOfGuests > 1
                            ) {
                                Surface(
                                    color = if (numberOfGuests > 1) PrimaryBlue else Color.LightGray,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Remove,
                                        contentDescription = "Diminuer",
                                        tint = Color.White,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            IconButton(
                                onClick = { if (numberOfGuests < roomCapacity) numberOfGuests++ },
                                enabled = numberOfGuests < roomCapacity
                            ) {
                                Surface(
                                    color = if (numberOfGuests < roomCapacity) PrimaryBlue else Color.LightGray,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = "Augmenter",
                                        tint = Color.White,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (numberOfNights > 0) {
                    Spacer(Modifier.height(24.dp))

                    Surface(
                        color = Color(0xFFEFF6FF),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "Résumé",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )

                            Spacer(Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${roomPrice.toInt()} MAD × $numberOfNights nuit${if (numberOfNights > 1) "s" else ""}",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    "${(roomPrice * numberOfNights).toInt()} MAD",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            Divider()
                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Total",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                                Text(
                                    "${totalPrice.toInt()} MAD",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }

                errorMessage?.let {
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        color = Color(0xFFFEE2E2),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Error,
                                contentDescription = null,
                                tint = Color(0xFFDC2626)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(it, color = Color(0xFF991B1B), fontSize = 14.sp)
                        }
                    }
                }

                Spacer(Modifier.height(100.dp))
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter),
            color = CardBackground,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Button(
                    onClick = {
                        if (startDate != null && endDate != null) {
                            viewModel.createBooking(
                                roomId = roomId,
                                hotelId = hotelId,
                                startDate = startDate!!,
                                endDate = endDate!!,
                                numberOfGuests = numberOfGuests
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = startDate != null && endDate != null && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Confirmer la réservation",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DateCard(
    label: String,
    date: Date?,
    dateFormatter: SimpleDateFormat,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        color = if (enabled) CardBackground else Color.LightGray.copy(alpha = 0.3f),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = if (enabled) 2.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                fontSize = 12.sp,
                color = if (enabled) Color.Gray else Color.Gray.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(8.dp))
            Icon(
                Icons.Default.CalendarToday,
                contentDescription = null,
                tint = if (enabled) PrimaryBlue else Color.Gray.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                date?.let { dateFormatter.format(it) } ?: "Sélectionner",
                fontSize = 14.sp,
                fontWeight = if (date != null) FontWeight.Bold else FontWeight.Normal,
                color = if (enabled) {
                    if (date != null) PrimaryBlue else Color.Gray
                } else Color.Gray.copy(alpha = 0.5f)
            )
        }
    }
}

fun showDatePicker(
    context: android.content.Context,
    minDate: Date?,
    onDateSelected: (Date) -> Unit
) {
    val calendar = Calendar.getInstance()
    if (minDate != null) {
        calendar.time = minDate
        calendar.add(Calendar.DAY_OF_MONTH, 1)
    }

    val picker = DatePickerDialog(
        context,
        { _, year, month, day ->
            val selected = Calendar.getInstance()
            selected.set(year, month, day)
            onDateSelected(selected.time)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    if (minDate != null) {
        picker.datePicker.minDate = calendar.timeInMillis
    } else {
        picker.datePicker.minDate = System.currentTimeMillis()
    }

    picker.show()
}
