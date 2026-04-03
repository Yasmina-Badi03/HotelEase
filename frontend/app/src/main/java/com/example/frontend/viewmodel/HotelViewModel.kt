package com.example.frontend.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.api.HotelApi
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.Hotel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.create
import java.io.File

import androidx.lifecycle.ViewModelProvider
import android.content.Context
import com.example.frontend.database.AppDatabase
import com.example.frontend.repository.HotelRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class HotelViewModel(private val repository: HotelRepository) : ViewModel() {

    val hotels: StateFlow<List<Hotel>> = repository.getHotels()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedHotel = MutableStateFlow<Hotel?>(null)
    val selectedHotel: StateFlow<Hotel?> = _selectedHotel

    fun loadHotels() {
        viewModelScope.launch {
            try {
                repository.refreshHotels()
                Log.d("HotelVM", "✅ Hôtels actualisés depuis l'API")
            } catch (e: Exception) {
                Log.e("HotelVM", "❌ Erreur actualisation: ${e.message}")
            }
        }
    }

    fun loadHotelDetails(hotelId: String) {
        viewModelScope.launch {
            try {
                val hotel = hotels.value.find { it.id == hotelId }
                _selectedHotel.value = hotel

                if (hotel == null) {
                    loadHotels()
                    // Les hôtels se mettront à jour via le Flow
                }
            } catch (e: Exception) {
                Log.e("HotelVM", "Erreur loadHotelDetails", e)
            }
        }
    }
}

class HotelViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HotelViewModel::class.java)) {
            val database = AppDatabase.getDatabase(context)
            val api = RetrofitClient.instance.create<HotelApi>()
            val repository = HotelRepository(api, database.hotelDao())
            @Suppress("UNCHECKED_CAST")
            return HotelViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
