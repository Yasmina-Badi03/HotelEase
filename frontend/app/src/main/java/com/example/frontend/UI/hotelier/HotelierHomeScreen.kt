package com.example.frontend.ui.hotelier

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.frontend.navigation.HotelierNavHost
import com.example.frontend.navigation.HotelierRoute
import com.example.frontend.ui.hotelier.drawer.HotelierDrawer
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight



@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun HotelierMainScreen(
    onLogout: () -> Unit // Pass from parent (MainActivity/NavHost)
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val context = LocalContext.current
    
    val sharedPref = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
    val firstName = sharedPref.getString("user_firstName", "") ?: ""
    val lastName = sharedPref.getString("user_lastName", "") ?: ""
    val userName = if(firstName.isNotEmpty()) "$firstName $lastName" else "Hôtelier"

    val items = listOf(
        HotelierRoute.MyHotels,
        HotelierRoute.Reservations,
        HotelierRoute.Reviews
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Hotel", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFF1C2459))
                        Text("Ease", fontWeight = FontWeight.Light, fontSize = 24.sp, color = Color(0xFF1C2459))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Déconnexion", tint = Color(0xFF1C2459))
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(getIconForRoute(screen), contentDescription = null) },
                        label = { Text(getLabelForRoute(screen)) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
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
    ) { padding ->
        HotelierNavHost(navController, padding)
    }
}

fun getIconForRoute(route: HotelierRoute): ImageVector {
    return when (route) {
        HotelierRoute.MyHotels -> Icons.Default.Business
        HotelierRoute.Reservations -> Icons.Default.EventNote
        HotelierRoute.Reviews -> Icons.Default.Star
        else -> Icons.Default.Home
    }
}

fun getLabelForRoute(route: HotelierRoute): String {
    return when (route) {
        HotelierRoute.MyHotels -> "Mes Hôtels"
        HotelierRoute.Reservations -> "Réservations"
        HotelierRoute.Reviews -> "Avis"
        else -> ""
    }
}

