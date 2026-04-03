package com.example.frontend.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.frontend.api.HotelApi

class HotelierHotelViewModelFactory(
    private val api: HotelApi
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HotelierHotelViewModel::class.java)) {
            return HotelierHotelViewModel(api) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
