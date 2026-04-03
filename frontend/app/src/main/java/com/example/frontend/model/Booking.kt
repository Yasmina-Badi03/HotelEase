package com.example.frontend.model

import com.google.gson.annotations.SerializedName
import java.util.Date

// Modèle pour la création de réservation
data class Booking(
    @SerializedName("_id")
    val id: String,

    @SerializedName("clientId")
    val clientId: String,

    @SerializedName("roomId")
    val roomId: String,

    @SerializedName("hotelId")
    val hotelId: String,

    @SerializedName("reservationDate")
    val reservationDate: Date,

    @SerializedName("startDate")
    val startDate: Date,

    @SerializedName("endDate")
    val endDate: Date,

    @SerializedName("numberOfNights")
    val numberOfNights: Int,

    @SerializedName("numberOfGuests")
    val numberOfGuests: Int,

    @SerializedName("totalPrice")
    val totalPrice: Double,

    @SerializedName("status")
    val status: String,

    @SerializedName("createdAt")
    val createdAt: Date?,

    @SerializedName("updatedAt")
    val updatedAt: Date?
)

// ✅ Nouveau modèle pour afficher les détails complets
data class BookingWithDetails(
    @SerializedName("_id")
    val id: String,

    @SerializedName("clientId")
    val clientId: String,

    @SerializedName("roomId")
    val roomId: RoomInfo,  // Objet complet

    @SerializedName("hotelId")
    val hotelId: HotelInfo,  // Objet complet

    @SerializedName("reservationDate")
    val reservationDate: Date,

    @SerializedName("startDate")
    val startDate: Date,

    @SerializedName("endDate")
    val endDate: Date,

    @SerializedName("numberOfNights")
    val numberOfNights: Int,

    @SerializedName("numberOfGuests")
    val numberOfGuests: Int,

    @SerializedName("totalPrice")
    val totalPrice: Double,

    @SerializedName("status")
    val status: String,

    @SerializedName("createdAt")
    val createdAt: Date?,

    @SerializedName("updatedAt")
    val updatedAt: Date?
) {
    // Propriétés dérivées
    val roomNumber: String?
        get() = roomId.number

    val roomType: String?
        get() = roomId.type

    val roomPrice: Double?
        get() = roomId.price

    val hotelName: String?
        get() = hotelId.name

    val city: String?
        get() = hotelId.city

    val country: String?
        get() = hotelId.country
}

data class RoomInfo(
    @SerializedName("_id")
    val id: String?,

    @SerializedName("number")
    val number: String?,

    @SerializedName("type")
    val type: String?,

    @SerializedName("price")
    val price: Double?
)

data class HotelInfo(
    @SerializedName("_id")
    val id: String?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("city")
    val city: String?,

    @SerializedName("country")
    val country: String?
)

data class CreateBookingRequest(
    val roomId: String,
    val hotelId: String,
    val startDate: String,
    val endDate: String,
    val numberOfGuests: Int
)

data class BookingResponse(
    val message: String,
    val booking: Booking
)

data class ClientInfo(
    @SerializedName("_id") val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String?
)

data class HotelierBooking(
    @SerializedName("_id") val id: String,
    @SerializedName("clientId") val client: ClientInfo, // Populated
    @SerializedName("roomId") val room: RoomInfo, // Populated
    @SerializedName("hotelId") val hotel: HotelInfo, // Populated
    val reservationDate: Date,
    val startDate: Date,
    val endDate: Date,
    val numberOfNights: Int,
    val numberOfGuests: Int,
    val totalPrice: Double,
    val status: String,
    val createdAt: Date?,
    val updatedAt: Date?
)

data class UpdateBookingStatusRequest(
    val status: String
)