// viewmodel/RoomViewModelFactory.kt
package com.example.frontend.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.frontend.api.RoomApi

class RoomViewModelFactory(
    private val api: RoomApi
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoomViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RoomViewModel(api) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}