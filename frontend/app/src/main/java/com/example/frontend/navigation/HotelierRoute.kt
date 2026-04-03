package com.example.frontend.navigation

sealed class HotelierRoute(val route: String) {
    object MyHotels : HotelierRoute("my_hotels")
    object Rooms : HotelierRoute("rooms/{hotelId}")
    object Reservations : HotelierRoute("reservations")
    object Reviews : HotelierRoute("reviews")
}
