package com.example.frontend.viewmodel

import androidx.lifecycle.*
import com.example.frontend.repository.HotelierRepository
import kotlinx.coroutines.launch
import com.example.frontend.model.User
import android.util.Log

class HotelierViewModel : ViewModel() {
    private val repo = HotelierRepository()
    val hoteliers = MutableLiveData<List<User>>(emptyList())

    val loading = MutableLiveData(false)
    val error = MutableLiveData<String?>(null)

    fun fetchHoteliers() {
        viewModelScope.launch {
            loading.value = true
            try {
                val res = repo.getHoteliers()
                if (res.isSuccessful) {
                    hoteliers.value = res.body() ?: emptyList()
                    Log.d("HotelierVM", "Succès: ${hoteliers.value?.size} hôteliers fetched")
                } else {
                    error.value = "Erreur API: code ${res.code()} - ${res.message()}"
                    Log.e("HotelierVM", "Erreur API: ${res.code()} - ${res.message()}")
                    hoteliers.value = emptyList()
                }
            } catch (e: Exception) {
                error.value = "Exception réseau: ${e.message}"
                Log.e("HotelierVM", "Exception: ${e.message}", e)
                hoteliers.value = emptyList()
            } finally {
                loading.value = false
            }
        }
    }

    fun deleteHotelier(id: String) {
        viewModelScope.launch {
            repo.deleteHotelier(id)
            fetchHoteliers()
        }
    }

    fun addHotelier(data: Map<String, String>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val res = repo.addHotelier(data)
                if (res.isSuccessful) {
                    val currentList = hoteliers.value ?: emptyList()
                    res.body()?.let { hoteliers.value = currentList + it }
                    onSuccess()
                } else {
                    error.value = "Erreur ajout hotelier: ${res.code()}"
                }
            } catch (e: Exception) {
                error.value = "Exception: ${e.message}"
            }
        }
    }

    fun updateHotelier(id: String, data: Map<String, String>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                Log.d("HotelierViewModel", "Updating hotelier $id with data: $data")
                val res = repo.updateHotelier(id, data)

                if (res.isSuccessful) {
                    Log.d("HotelierViewModel", "Update successful")
                    fetchHoteliers() // Recharger la liste complète
                    onSuccess()
                } else {
                    val errorBody = res.errorBody()?.string()
                    val errorMsg = "Erreur ${res.code()}: ${errorBody ?: res.message()}"
                    Log.e("HotelierViewModel", errorMsg)
                    error.value = errorMsg
                }
            } catch (e: Exception) {
                val errorMsg = "Exception: ${e.message}"
                Log.e("HotelierViewModel", errorMsg, e)
                error.value = errorMsg
            } finally {
                loading.value = false
            }
        }

    }
}
