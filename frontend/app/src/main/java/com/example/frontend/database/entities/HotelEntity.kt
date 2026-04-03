package com.example.frontend.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.frontend.model.Hotel

@Entity(tableName = "hotels")
data class HotelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String?,
    val address: String,
    val city: String,
    val country: String,
    val rating: Double,
    val reviewCount: Int,
    val mainImage: String?,
    // Pour simplifier, on stocke amenities sous forme de string séparée par des virgules
    val amenities: String
) {
    fun toHotel(): Hotel {
        return Hotel(
            id = id,
            name = name,
            description = description,
            address = address,
            city = city,
            country = country,
            rating = rating,
            reviewCount = reviewCount,
            mainImage = mainImage,
            images = emptyList(), // On pourra ajouter une table pour les images si besoin
            amenities = if (amenities.isEmpty()) emptyList() else amenities.split(",")
        )
    }

    companion object {
        fun fromHotel(hotel: Hotel): HotelEntity {
            return HotelEntity(
                id = hotel.id ?: "",
                name = hotel.name,
                description = hotel.description,
                address = hotel.address,
                city = hotel.city,
                country = hotel.country,
                rating = hotel.rating,
                reviewCount = hotel.reviewCount,
                mainImage = hotel.mainImage,
                amenities = hotel.amenities.joinToString(",")
            )
        }
    }
}
