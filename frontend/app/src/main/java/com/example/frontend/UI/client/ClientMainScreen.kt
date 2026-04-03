package com.example.frontend.ui.client

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.frontend.ui.BookingConfirmationScreen
import com.example.frontend.ui.DateSelectionScreen
import com.example.frontend.ui.HotelDetailsScreen
import com.example.frontend.ui.HotelDiscoverOnlyScreen
import com.example.frontend.viewmodel.HotelViewModel
import com.example.frontend.model.Hotel

sealed class ClientRoute(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : ClientRoute("client_home", "Accueil", Icons.Default.Home)
    object Reservations : ClientRoute("client_reservations", "Réservations", Icons.Default.DateRange)
    object Profile : ClientRoute("client_profile", "Profil", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientMainScreen(
    navController: NavController,
    onLogout: () -> Unit
) {
    val clientNavController = rememberNavController()
    val context = LocalContext.current
    val hotelViewModel: HotelViewModel = viewModel(
        factory = com.example.frontend.viewmodel.HotelViewModelFactory(context)
    )

    val items = listOf(
        ClientRoute.Home,
        ClientRoute.Reservations,
        ClientRoute.Profile
    )

    val sharedPref = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
    val firstName = sharedPref.getString("user_firstName", "") ?: ""
    val lastName = sharedPref.getString("user_lastName", "") ?: ""
    val userName = if(firstName.isNotEmpty()) "$firstName $lastName" else "Client"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Hotel", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 24.sp, color = androidx.compose.ui.graphics.Color(0xFF1C2459))
                        Text("Ease", fontWeight = androidx.compose.ui.text.font.FontWeight.Light, fontSize = 24.sp, color = androidx.compose.ui.graphics.Color(0xFF1C2459))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.ui.graphics.Color.White
                ),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Déconnexion", tint = androidx.compose.ui.graphics.Color(0xFF1C2459))
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by clientNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = { Text(screen.title) },
                        selected = currentDestination
                            ?.hierarchy
                            ?.any { it.route == screen.route } == true,
                        onClick = {
                            clientNavController.navigate(screen.route) {
                                popUpTo(clientNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = clientNavController,
            startDestination = ClientRoute.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(ClientRoute.Home.route) {
                HotelDiscoverOnlyScreen(
                    navController = clientNavController,
                    viewModel = hotelViewModel,
                    userName = userName
                )
            }

            composable(
                route = "hotel_details/{hotelId}",
                arguments = listOf(
                    navArgument("hotelId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val hotelId = backStackEntry.arguments?.getString("hotelId")
                
                // ✅ Observation réactive des hôtels (correction du problème .value)
                val hotels by hotelViewModel.hotels.collectAsState()
                val hotel = remember(hotels, hotelId) {
                    hotels.find { it.id == hotelId }
                }

                if (hotel != null) {
                    HotelDetailsScreen(
                        navController = clientNavController,
                        hotel = hotel
                    )
                } else if (hotels.isEmpty()) {
                    // En cours de chargement
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = androidx.compose.ui.graphics.Color(0xFF1C2459))
                    }
                } else {
                    // Non trouvé après chargement
                    LaunchedEffect(Unit) {
                        clientNavController.popBackStack()
                    }
                }
            }

            // ✅ Route de sélection de dates avec paramètres
            composable(
                route = "date_selection/{hotelId}/{roomId}?hotelName={hotelName}&roomNumber={roomNumber}&roomType={roomType}&roomPrice={roomPrice}&roomCapacity={roomCapacity}",
                arguments = listOf(
                    navArgument("hotelId") { type = NavType.StringType },
                    navArgument("roomId") { type = NavType.StringType },
                    navArgument("hotelName") { type = NavType.StringType },
                    navArgument("roomNumber") { type = NavType.StringType },
                    navArgument("roomType") { type = NavType.StringType },
                    navArgument("roomPrice") { type = NavType.FloatType },
                    navArgument("roomCapacity") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                DateSelectionScreen(
                    navController = clientNavController,
                    hotelId = backStackEntry.arguments?.getString("hotelId") ?: "",
                    roomId = backStackEntry.arguments?.getString("roomId") ?: "",
                    hotelName = backStackEntry.arguments?.getString("hotelName") ?: "",
                    roomNumber = backStackEntry.arguments?.getString("roomNumber") ?: "",
                    roomType = backStackEntry.arguments?.getString("roomType") ?: "",
                    roomPrice = backStackEntry.arguments?.getFloat("roomPrice") ?: 0f,
                    roomCapacity = backStackEntry.arguments?.getInt("roomCapacity") ?: 1
                )
            }

            composable("booking_confirmation") {
                BookingConfirmationScreen(navController = clientNavController)
            }

            composable(ClientRoute.Reservations.route) {
                ClientReservationsScreen(
                    onSessionExpired = {
                        onLogout()
                    }
                )
            }

            composable(ClientRoute.Profile.route) {
                ClientProfileScreen(onLogout = onLogout)
            }
        }
    }
}