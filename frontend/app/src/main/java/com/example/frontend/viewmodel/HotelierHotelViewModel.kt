// HotelierHotelViewModel.kt - Ajoutez cette fonction
package com.example.frontend.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.api.HotelApi
import com.example.frontend.model.Hotel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.util.Log
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody


class HotelierHotelViewModel(
    private val api: HotelApi
) : ViewModel() {

    private val _hotels = MutableStateFlow<List<Hotel>>(emptyList())
    val hotels: StateFlow<List<Hotel>> = _hotels

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadMyHotels(token: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val res = api.getMyHotels("Bearer $token")
                _hotels.value = res
                Log.d("HotelierHotelVM", "Hôtels fetched: ${res.size}")
            } catch (e: Exception) {
                _error.value = e.message
                Log.e("HotelierHotelVM", "Erreur fetchMyHotels", e)
            } finally {
                _loading.value = false
            }
        }
    }


    fun addHotel(
        token: String,
        name: String,
        address: String,
        city: String,
        country: String,
        description: String,
        amenities: RequestBody,           // ✅ RequestBody (JSON string)
        images: List<MultipartBody.Part>, // ✅ liste
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val nameBody = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val addressBody = address.toRequestBody("text/plain".toMediaTypeOrNull())
                val cityBody = city.toRequestBody("text/plain".toMediaTypeOrNull())
                val countryBody = country.toRequestBody("text/plain".toMediaTypeOrNull())
                val descriptionBody = description.toRequestBody("text/plain".toMediaTypeOrNull())

                // ✅ Appel CORRECT → token en 1ᵉʳ, amenities, images = List
                val hotel = api.addHotel(
                    token = "Bearer $token",  // 🔑 Header
                    name = nameBody,
                    address = addressBody,
                    city = cityBody,
                    country = countryBody,
                    description = descriptionBody,
                    amenities = amenities,
                    images = images
                )

                loadMyHotels(token)
                onSuccess()
                Log.d("HotelierHotelVM", "Hôtel ajouté: ${hotel.name}")
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Échec de l'ajout de l'hôtel"
                _error.value = errorMsg
                onError(errorMsg)
                Log.e("HotelierHotelVM", "Erreur addHotel", e)
            } finally {
                _loading.value = false
            }
        }
    }
    fun updateHotel(
        token: String,
        hotelId: String,

        name: String,
        address: String,
        city: String,
        country: String,
        description: String,

        amenities: RequestBody,
        images: List<MultipartBody.Part>,

        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = api.updateHotel(
                    token = "Bearer $token",
                    hotelId = hotelId,

                    name = name.toRequestBody("text/plain".toMediaTypeOrNull()),
                    address = address.toRequestBody("text/plain".toMediaTypeOrNull()),
                    city = city.toRequestBody("text/plain".toMediaTypeOrNull()),
                    country = country.toRequestBody("text/plain".toMediaTypeOrNull()),
                    description = description.toRequestBody("text/plain".toMediaTypeOrNull()),
                    amenities = amenities,
                    images = images
                )

                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    onError("Erreur mise à jour (${response.code()})")
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Erreur réseau")
            }
        }
    }


    fun deleteHotel(
        token: String,
        hotelId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                api.deleteHotel(
                    token = "Bearer $token",
                    id = hotelId   // ✅ NOM IDENTIQUE
                )

                // 🔥 METTRE À JOUR L'ÉTAT → Compose se rafraîchit
                _hotels.value = _hotels.value.filter { it.id != hotelId }

                onSuccess()
                Log.d("HotelierHotelVM", "Hôtel supprimé: $hotelId")
            } catch (e: Exception) {
                Log.e("HotelierHotelVM", "Erreur suppression", e)
                onError(e.message ?: "Erreur suppression")
            }
        }
    }



}


