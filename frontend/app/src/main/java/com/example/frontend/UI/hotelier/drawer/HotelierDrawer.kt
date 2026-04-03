package com.example.frontend.ui.hotelier.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.frontend.navigation.HotelierRoute

@Composable
fun HotelierDrawer(
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(20.dp)
    ) {

        Text(
            text = "Espace Hôtelier",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Gestion de vos hôtels",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))
        Divider()
        Spacer(Modifier.height(16.dp))

        // 🔹 MENU
        DrawerItem(
            icon = Icons.Default.Hotel,
            label = "Mes hôtels"
        ) {
            onNavigate(HotelierRoute.MyHotels.route)
        }

        DrawerItem(
            icon = Icons.Default.EventAvailable,
            label = "Réservations"
        ) {
            onNavigate(HotelierRoute.Reservations.route)
        }

        DrawerItem(
            icon = Icons.Default.RateReview,
            label = "Avis"
        ) {
            onNavigate(HotelierRoute.Reviews.route)
        }

        Spacer(Modifier.weight(1f))
        Divider()
        Spacer(Modifier.height(12.dp))

        //  DÉCONNEXION
        DrawerItem(
            icon = Icons.Default.Logout,
            label = "Se déconnecter",
            color = MaterialTheme.colorScheme.error
        ) {
            onLogout()
        }
    }

    }


@Composable
fun DrawerItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(16.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
    }}
