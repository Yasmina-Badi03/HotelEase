package com.example.frontend.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.frontend.api.BookingApi
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.BookingWithDetails
import com.example.frontend.model.CreateBookingRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

import com.example.frontend.database.AppDatabase
import com.example.frontend.repository.BookingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class BookingViewModel(
    private val context: Context,
    private val repository: BookingRepository
) : ViewModel() {

    private val bookingApi: BookingApi = RetrofitClient.getBookingApi(context)

    val bookings: StateFlow<List<BookingWithDetails>> = repository.getBookings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedDate = MutableStateFlow<Long?>(null)
    val selectedDate: StateFlow<Long?> = _selectedDate

    // --- Hotelier Features (Source flows) ---
    private val _hotelierBookings = MutableStateFlow<List<com.example.frontend.model.HotelierBooking>>(emptyList())
    val hotelierBookings: StateFlow<List<com.example.frontend.model.HotelierBooking>> = _hotelierBookings

    // --- Filtered Flows (Dependent on above) ---
    val filteredBookings: StateFlow<List<BookingWithDetails>> = combine(
        bookings,
        _searchQuery,
        _selectedDate
    ) { bookingsList, query, date ->
        bookingsList.filter { booking ->
            val cityMatches = query.isEmpty() || booking.city?.contains(query, ignoreCase = true) == true
            val dateMatches = date == null || isDateWithinBooking(date, booking.startDate, booking.endDate)
            cityMatches && dateMatches
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredHotelierBookings: StateFlow<List<com.example.frontend.model.HotelierBooking>> = combine(
        hotelierBookings,
        _searchQuery, 
        _selectedDate
    ) { bookingsList, query, date ->
        bookingsList.filter { booking ->
            val cityMatches = query.isEmpty() || booking.hotel.city?.contains(query, ignoreCase = true) == true
            val dateMatches = date == null || isDateWithinBooking(date, booking.startDate, booking.endDate)
            cityMatches && dateMatches
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun isDateWithinBooking(dateMillis: Long, startDate: Date, endDate: Date): Boolean {
        // Normaliser à minuit pour comparer les jours
        val calendar = Calendar.getInstance()
        
        calendar.timeInMillis = dateMillis
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val targetDate = calendar.time

        calendar.time = startDate
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.time

        calendar.time = endDate
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val end = calendar.time

        return !targetDate.before(start) && !targetDate.after(end)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedDate(dateMillis: Long?) {
        _selectedDate.value = dateMillis
    }
// ... rest of state members ...
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    private fun getToken(): String? {
        val prefs = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        return prefs.getString("jwt_token", null)
    }

    fun loadClientBookings() {
        viewModelScope.launch {
            Log.d("BookingVM", "📥 Chargement des réservations (Cache + API)")

            if (getToken().isNullOrEmpty()) {
                _errorMessage.value = "Session expirée. Veuillez vous reconnecter"
                return@launch
            }

            _isLoading.value = true
            _errorMessage.value = null

            try {
                repository.refreshClientBookings()
                Log.d("BookingVM", "✅ Réservations actualisées depuis l'API")
            } catch (e: Exception) {
                _errorMessage.value = "Erreur actualisation API : ${e.message}"
                Log.e("BookingVM", "❌ Exception loadClientBookings", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createBooking(
        roomId: String,
        hotelId: String,
        startDate: Date,
        endDate: Date,
        numberOfGuests: Int
    ) {
        viewModelScope.launch {
            Log.d("BookingVM", "🎯 Tentative de création de réservation")
            
            if (getToken().isNullOrEmpty()) {
                _errorMessage.value = "Session expirée. Veuillez vous reconnecter"
                return@launch
            }

            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                val isoFormat = SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                    Locale.US
                ).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }

                val request = CreateBookingRequest(
                    roomId = roomId,
                    hotelId = hotelId,
                    startDate = isoFormat.format(startDate),
                    endDate = isoFormat.format(endDate),
                    numberOfGuests = numberOfGuests
                )

                val response = bookingApi.createBooking(request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        _successMessage.value = body.message
                        loadClientBookings()
                    }
                } else {
                    _errorMessage.value = "Erreur : ${response.code()}"
                }

            } catch (e: Exception) {
                _errorMessage.value = "Erreur : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadHotelierBookings() {
        viewModelScope.launch {
            if (getToken().isNullOrEmpty()) return@launch
            _isLoading.value = true
            try {
                val response = bookingApi.getHotelierBookings()
                if (response.isSuccessful && response.body() != null) {
                    _hotelierBookings.value = response.body()!!
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateBookingStatus(bookingId: String, newStatus: String) {
        viewModelScope.launch {
            if (getToken().isNullOrEmpty()) return@launch
            _isLoading.value = true
            try {
                val request = com.example.frontend.model.UpdateBookingStatusRequest(status = newStatus)
                val response = bookingApi.updateBookingStatus(bookingId, request)
                if (response.isSuccessful) {
                    _hotelierBookings.value = _hotelierBookings.value.map { booking ->
                        if (booking.id == bookingId) booking.copy(status = newStatus) else booking
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}

class BookingViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookingViewModel::class.java)) {
            val database = AppDatabase.getDatabase(context)
            val api = RetrofitClient.getBookingApi(context)
            val repository = BookingRepository(api, database.bookingDao())
            @Suppress("UNCHECKED_CAST")
            return BookingViewModel(context, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
