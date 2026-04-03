// viewmodel/RoomViewModel.kt
package com.example.frontend.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.api.RoomApi
import com.example.frontend.model.Room
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class RoomViewModel(
    private val api: RoomApi
) : ViewModel() {

    // =======================
    // STATE
    // =======================

    private val _rooms = MutableStateFlow<List<Room>>(emptyList())
    val rooms: StateFlow<List<Room>> = _rooms

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // =======================
    // LOAD ROOMS (PRIVATE)
    // =======================

    fun loadRooms(token: String, hotelId: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                Log.d("RoomViewModel", "🔐 Appel API privé: hotels/$hotelId/rooms")
                val res = api.getRoomsByHotel("Bearer $token", hotelId)
                _rooms.value = res
                Log.d("RoomViewModel", "✅ ${res.size} chambres chargées (privé)")
            } catch (e: Exception) {
                val msg = e.message ?: "Erreur inconnue"
                _error.value = msg
                Log.e("RoomViewModel", "❌ Erreur loadRooms: $msg", e)
            } finally {
                _loading.value = false
            }
        }
    }

    // =======================
    // LOAD ROOMS (PUBLIC)
    // =======================

    fun loadPublicRooms(hotelId: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                Log.d("RoomViewModel", "🌐 Appel API public: hotels/rooms/public/hotel/$hotelId")
                val res = api.getPublicRoomsByHotel(hotelId)
                _rooms.value = res
                Log.d("RoomViewModel", "✅ ${res.size} chambres chargées (public)")
            } catch (e: Exception) {
                val msg = e.message ?: "Erreur inconnue"
                _error.value = msg
                Log.e("RoomViewModel", "❌ Erreur loadPublicRooms: $msg", e)
                e.printStackTrace()
            } finally {
                _loading.value = false
            }
        }
    }

    // =======================
    // ADD ROOM
    // =======================

    fun addRoom(
        context: Context,
        token: String,
        hotelId: String,
        number: String,
        type: String,
        price: Double,
        capacity: Int,
        description: String?,
        imageUris: List<Uri>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val numberBody = number.toRequestBody("text/plain".toMediaType())
                val typeBody = type.toRequestBody("text/plain".toMediaType())
                val priceBody = price.toString().toRequestBody("text/plain".toMediaType())
                val capacityBody = capacity.toString().toRequestBody("text/plain".toMediaType())
                val descriptionBody = description?.toRequestBody("text/plain".toMediaType())

                val imageParts = imageUris.mapIndexed { index, uri ->
                    val file = uriToFile(context, uri, "room_image_$index.jpg")
                    val requestFile = file.asRequestBody("image/*".toMediaType())
                    MultipartBody.Part.createFormData("images", file.name, requestFile)
                }

                api.addRoom(
                    token = "Bearer $token",
                    hotelId = hotelId,
                    number = numberBody,
                    type = typeBody,
                    price = priceBody,
                    capacity = capacityBody,
                    description = descriptionBody,
                    images = imageParts
                )

                loadRooms(token, hotelId)
                onSuccess()

            } catch (e: Exception) {
                val msg = e.message ?: "Erreur lors de l'ajout"
                _error.value = msg
                onError(msg)
                Log.e("RoomViewModel", "Erreur addRoom", e)
            } finally {
                _loading.value = false
            }
        }
    }

    // =======================
    // UPDATE ROOM
    // =======================

    fun updateRoom(
        context: Context,
        token: String,
        hotelId: String,
        roomId: String,
        number: String,
        type: String,
        price: Double,
        capacity: Int,
        description: String?,
        isAvailable: Boolean,
        newImageUris: List<Uri>,
        keepExistingImages: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val imageParts = newImageUris.mapIndexed { index, uri ->
                    val file = uriToFile(context, uri, "room_update_$index.jpg")
                    val requestFile = file.asRequestBody("image/*".toMediaType())
                    MultipartBody.Part.createFormData("images", file.name, requestFile)
                }

                api.updateRoom(
                    token = "Bearer $token",
                    hotelId = hotelId,
                    roomId = roomId,
                    number = number.toRequestBody("text/plain".toMediaType()),
                    type = type.toRequestBody("text/plain".toMediaType()),
                    price = price.toString().toRequestBody("text/plain".toMediaType()),
                    capacity = capacity.toString().toRequestBody("text/plain".toMediaType()),
                    description = description?.toRequestBody("text/plain".toMediaType()),
                    isAvailable = isAvailable.toString().toRequestBody("text/plain".toMediaType()),
                    keepExistingImages = keepExistingImages.toString().toRequestBody("text/plain".toMediaType()),
                    images = imageParts
                )

                loadRooms(token, hotelId)
                onSuccess()

            } catch (e: Exception) {
                val msg = e.message ?: "Erreur lors de la modification"
                _error.value = msg
                onError(msg)
                Log.e("RoomViewModel", "Erreur updateRoom", e)
            } finally {
                _loading.value = false
            }
        }
    }

    // =======================
    // DELETE ROOM
    // =======================

    fun deleteRoom(
        token: String,
        hotelId: String,
        roomId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                api.deleteRoom("Bearer $token", hotelId, roomId)
                loadRooms(token, hotelId)
                onSuccess()
            } catch (e: Exception) {
                val msg = e.message ?: "Erreur suppression"
                _error.value = msg
                onError(msg)
                Log.e("RoomViewModel", "Erreur deleteRoom", e)
            } finally {
                _loading.value = false
            }
        }
    }

    // =======================
    // UTILS
    // =======================

    private fun uriToFile(context: Context, uri: Uri, fileName: String): File {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open URI: $uri")

        val file = File(context.cacheDir, fileName)
        FileOutputStream(file).use { output ->
            inputStream.use { input ->
                input.copyTo(output)
            }
        }
        return file
    }

    // =======================
// UPDATE AVAILABILITY
// =======================

    fun updateAvailability(
        token: String,
        hotelId: String,
        roomId: String,
        isAvailable: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                api.updateRoomAvailability(
                    token = "Bearer $token",
                    hotelId = hotelId,
                    roomId = roomId,
                    body = mapOf("isAvailable" to isAvailable)
                )

                loadRooms(token, hotelId)
                onSuccess()

            } catch (e: Exception) {
                val msg = e.message ?: "Erreur modification disponibilité"
                _error.value = msg
                onError(msg)
                Log.e("RoomViewModel", "Erreur updateAvailability", e)
            }
        }
    }


}
