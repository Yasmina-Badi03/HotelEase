package com.example.frontend.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.frontend.model.BookingWithDetails
import com.example.frontend.model.HotelInfo
import com.example.frontend.model.RoomInfo
import java.util.Date

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val clientId: String,
    val hotelId: String,
    val hotelName: String?,
    val city: String?,
    val country: String?,
    val roomId: String?,
    val roomNumber: String?,
    val roomType: String?,
    val roomPrice: Double?,
    val startDate: Long, // Stocké comme Long (Date.time)
    val endDate: Long,
    val totalPrice: Double,
    val status: String
) {
    fun toBookingWithDetails(): BookingWithDetails {
        return BookingWithDetails(
            id = id,
            clientId = clientId,
            hotelId = HotelInfo(id = hotelId, name = hotelName, city = city, country = country),
            roomId = RoomInfo(id = roomId, number = roomNumber, type = roomType, price = roomPrice),
            reservationDate = Date(), // Placeholder as it's not and-line critical
            startDate = Date(startDate),
            endDate = Date(endDate),
            numberOfNights = ((endDate - startDate) / (1000 * 60 * 60 * 24)).toInt(),
            numberOfGuests = 1, // Default
            totalPrice = totalPrice,
            status = status,
            createdAt = null,
            updatedAt = null
        )
    }

    companion object {
        fun fromBookingWithDetails(booking: BookingWithDetails): BookingEntity {
            return BookingEntity(
                id = booking.id,
                clientId = booking.clientId,
                hotelId = booking.hotelId.id ?: "",
                hotelName = booking.hotelName,
                city = booking.city,
                country = booking.country,
                roomId = booking.roomId.id,
                roomNumber = booking.roomNumber,
                roomType = booking.roomType,
                roomPrice = booking.roomPrice,
                startDate = booking.startDate.time,
                endDate = booking.endDate.time,
                totalPrice = booking.totalPrice,
                status = booking.status
            )
        }
    }
}
