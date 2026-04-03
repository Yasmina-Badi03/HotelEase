
package com.example.frontend.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object Spacing {
    val small = 4.dp
    val medium = 8.dp
    val large = 12.dp
    val xLarge = 16.dp
    val xxLarge = 24.dp
}

object Shapes {
    val card = RoundedCornerShape(12.dp)
    val image = RoundedCornerShape(8.dp)
    val thumbnail = RoundedCornerShape(6.dp)
}

@Composable
fun headlineMedium(): TextStyle = MaterialTheme.typography.titleMedium.copy(
    fontWeight = FontWeight.Bold,
    color = MaterialTheme.colorScheme.onSurface
)

@Composable
fun bodyMediumSecondary(): TextStyle = MaterialTheme.typography.bodyMedium.copy(
    color = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
fun captionSecondary(): TextStyle = MaterialTheme.typography.labelSmall.copy(
    color = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
fun hotelCardColors() = CardDefaults.cardColors(
    containerColor = MaterialTheme.colorScheme.surface
)

@Composable
fun hotelCardElevation() = CardDefaults.cardElevation(defaultElevation = 2.dp)