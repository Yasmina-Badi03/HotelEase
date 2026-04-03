package com.example.frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.frontend.ui.HotelEaseTheme
import com.example.frontend.ui.HotelListScreen
import com.example.frontend.ui.HotelDetailsScreen
import com.example.frontend.ui.DateSelectionScreen
import com.example.frontend.ui.BookingConfirmationScreen
import com.example.frontend.ui.admin.AddHotelierScreen
import com.example.frontend.ui.admin.AdminHomeScreen
import com.example.frontend.ui.admin.EditHotelierScreen
import com.example.frontend.ui.client.ClientMainScreen
import com.example.frontend.ui.LoginScreen
import com.example.frontend.api.RetrofitClient
import com.example.frontend.api.HotelApi
import com.example.frontend.ui.client.ClientReservationsScreen
import com.example.frontend.ui.client.ClientRoute
import com.example.frontend.ui.hotelier.HotelierMainScreen
import com.example.frontend.ui.hotelier.hotels.AddHotelScreen
import com.example.frontend.viewmodel.HotelierHotelViewModel
import com.example.frontend.viewmodel.HotelierHotelViewModelFactory
import com.example.frontend.viewmodel.HotelViewModel
import com.example.frontend.viewmodel.HotelViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 🔹 Clear token on app start (as requested)
        val prefs = getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().apply()

        setContent {
            HotelEaseTheme {
                val api = RetrofitClient.instance.create(HotelApi::class.java)
                val hotelierHotelViewModel: HotelierHotelViewModel = viewModel(
                    factory = HotelierHotelViewModelFactory(api)
                )

                val context = LocalContext.current
                val hotelViewModel: HotelViewModel = viewModel(
                    factory = HotelViewModelFactory(context)
                )
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "hotel_list_screen",
                ) {
                    // Écran d'accueil avec liste d'hôtels
                    composable(
                        route = "hotel_list_screen?tab={tab}",
                        arguments = listOf(
                            navArgument("tab") { 
                                type = NavType.IntType 
                                defaultValue = 0
                            }
                        )
                    ) { backStackEntry ->
                        val tab = backStackEntry.arguments?.getInt("tab") ?: 0
                        
                        HotelListScreen(
                            navController = navController,
                            viewModel = hotelViewModel,
                            startTab = tab
                        )
                    }

                    // Détails d'hôtel (pour utilisateurs non connectés)
                    composable(
                        route = "hotel_details/{hotelId}",
                        arguments = listOf(
                            navArgument("hotelId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val hotelId = backStackEntry.arguments?.getString("hotelId")
                        val hotel = hotelViewModel.hotels.value.find { it.id == hotelId }

                        if (hotel != null) {
                            HotelDetailsScreen(
                                navController = navController,
                                hotel = hotel
                            )
                        } else {
                            navController.popBackStack()
                        }
                    }

                    // ✅ Sélection de dates avec paramètres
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
                            navController = navController,
                            hotelId = backStackEntry.arguments?.getString("hotelId") ?: "",
                            roomId = backStackEntry.arguments?.getString("roomId") ?: "",
                            hotelName = backStackEntry.arguments?.getString("hotelName") ?: "",
                            roomNumber = backStackEntry.arguments?.getString("roomNumber") ?: "",
                            roomType = backStackEntry.arguments?.getString("roomType") ?: "",
                            roomPrice = backStackEntry.arguments?.getFloat("roomPrice") ?: 0f,
                            roomCapacity = backStackEntry.arguments?.getInt("roomCapacity") ?: 1
                        )
                    }

                    //  Confirmation de réservation
                    composable("booking_confirmation") {
                        BookingConfirmationScreen(navController = navController)
                    }

                    // Login
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = { role ->
                                when (role) {
                                    "hotelier" -> navController.navigate("hotelier_root") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                    "client" -> navController.navigate("client_root") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                    "admin" -> navController.navigate("admin_root") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            },
                            onNavigateToRegister = {
                                // TODO: ajouter navigation vers l'écran d'inscription
                            }
                        )
                    }

                    // Client (avec navigation interne complète)
                    composable("client_root") {
                        val context = LocalContext.current
                        ClientMainScreen(
                            navController = navController,
                            onLogout = {
                                val prefs = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
                                prefs.edit().clear().apply()

                                navController.navigate("hotel_list_screen") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // Hotelier
                    composable("hotelier_root") {
                        val context = LocalContext.current
                        HotelierMainScreen(
                            onLogout = {
                                val prefs = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
                                prefs.edit().clear().apply()

                                navController.navigate("hotel_list_screen") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // Admin
                    composable("admin_root") {
                        val context = LocalContext.current
                        AdminHomeScreen(
                            onAdd = { navController.navigate("add_hotelier") },
                            onEdit = { id -> navController.navigate("edit_hotelier/$id") },
                            onLogout = {
                                val prefs = context.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
                                prefs.edit().clear().apply()

                                navController.navigate("hotel_list_screen") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // Ajouter un hôtelier
                    composable("add_hotelier") {
                        AddHotelierScreen(
                            onBack = { navController.popBackStack() },
                            viewModel = viewModel()
                        )
                    }

                    // Modifier un hôtelier
                    composable(
                        "edit_hotelier/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("id")
                        EditHotelierScreen(
                            id = id,
                            onBack = { navController.popBackStack() },
                            viewModel = viewModel()
                        )
                    }

                    // Ajouter un hôtel (pour hôtelier)
                    composable("add_hotel") {
                        AddHotelScreen(
                            navController = navController,
                            viewModel = hotelierHotelViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // Réservations client
                    composable(ClientRoute.Reservations.route) {
                        ClientReservationsScreen(
                            onSessionExpired = {
                                navController.navigate("hotel_list_screen") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}