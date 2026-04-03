package com.example.frontend.navigation

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.frontend.api.HotelApi
import com.example.frontend.api.RetrofitClient
import com.example.frontend.ui.hotelier.hotels.AddHotelScreen
import com.example.frontend.ui.hotelier.hotels.EditHotelScreen
import com.example.frontend.ui.hotelier.hotels.MyHotelsScreen
import com.example.frontend.ui.hotelier.reservations.ReservationsScreen
import com.example.frontend.ui.hotelier.reviews.ReviewsScreen
import com.example.frontend.ui.hotelier.rooms.RoomsScreen
import com.example.frontend.ui.hotelier.rooms.AddRoomScreen
import com.example.frontend.ui.hotelier.rooms.EditRoomScreen
import com.example.frontend.viewmodel.HotelierHotelViewModel
import com.example.frontend.viewmodel.HotelierHotelViewModelFactory
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun HotelierNavHost(
    navController: NavHostController,
    padding: PaddingValues
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
    val token = sharedPref.getString("jwt_token", null)

    // 🔐 Sécurité : si pas de token → on n'affiche RIEN (le parent gère la redirection)
    if (token == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // ✅ ViewModel partagé pour TOUT l'espace hôtelier
    val api = remember { RetrofitClient.instance.create(HotelApi::class.java) }
    val hotelViewModel: HotelierHotelViewModel = viewModel(
        factory = HotelierHotelViewModelFactory(api)
    )

    NavHost(
        navController = navController,
        startDestination = HotelierRoute.MyHotels.route,
        modifier = Modifier.padding(padding)
    ) {

        // 📌 Mes hôtels
        composable(HotelierRoute.MyHotels.route) {
            MyHotelsScreen(
                navController = navController,
                viewModel = hotelViewModel
            )
        }

        // 📌 Ajouter un hôtel
        composable("add_hotel") {
            AddHotelScreen(
                navController = navController,
                viewModel = hotelViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // 📌 Modifier un hôtel
        composable(
            route = "editHotel/{hotelId}",
            arguments = listOf(navArgument("hotelId") { type = NavType.StringType })
        ) { backStackEntry ->
            val hotelId = backStackEntry.arguments?.getString("hotelId") ?: return@composable
            LaunchedEffect(token) {
                hotelViewModel.loadMyHotels(token)
            }

            val hotelsState by hotelViewModel.hotels.collectAsState()
            val hotel = hotelsState.find { it.id == hotelId }

            if (hotel != null) {
                EditHotelScreen(
                    navController = navController,
                    viewModel = hotelViewModel,
                    hotel = hotel,
                    onBack = { navController.popBackStack() }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        // 📌 Chambres d'un hôtel
        composable("rooms/{hotelId}") { backStackEntry ->
            val hotelId = backStackEntry.arguments?.getString("hotelId") ?: return@composable
            RoomsScreen(
                navController = navController,
                hotelId = hotelId
            )
        }

        // 📌 Ajouter une chambre
        composable("add_room/{hotelId}") { backStackEntry ->
            val hotelId = backStackEntry.arguments?.getString("hotelId") ?: return@composable
            AddRoomScreen(
                navController = navController,
                hotelId = hotelId,
                onBack = { navController.popBackStack() }
            )
        }

        // 📌 Modifier une chambre
        composable(
            route = "edit_room/{hotelId}/{roomId}",
            arguments = listOf(
                navArgument("hotelId") { type = NavType.StringType },
                navArgument("roomId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val hotelId = backStackEntry.arguments?.getString("hotelId") ?: return@composable
            val roomId = backStackEntry.arguments?.getString("roomId") ?: return@composable
            EditRoomScreen(
                navController = navController,
                hotelId = hotelId,
                roomId = roomId,
                onBack = { navController.popBackStack() }
            )
        }

        // 📌 Réservations
        composable(HotelierRoute.Reservations.route) {
            com.example.frontend.ui.hotelier.HotelierReservationsScreen(
                onSessionExpired = {
                   // Redirect to login if session expired
                   // Assuming "login" is the route, or popping to start
                   navController.navigate("login") {
                       popUpTo(0)
                   }
                }
            )
        }

        // 📌 Avis
        composable(HotelierRoute.Reviews.route) {
            ReviewsScreen(navController = navController)
        }
    }
}