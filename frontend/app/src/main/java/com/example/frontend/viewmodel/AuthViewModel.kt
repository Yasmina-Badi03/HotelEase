package com.example.frontend.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException

private const val BASE_URL = "http://100.79.104.24:5000/api"

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext

    // Login
    fun login(email: String, password: String, callback: (success: Boolean, role: String?, message: String?) -> Unit) {
        val client = OkHttpClient()
        val json = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        val body = RequestBody.create("application/json".toMediaTypeOrNull(), json.toString())

        val request = Request.Builder()
            .url("$BASE_URL/auth/login")
            .post(body)
            .build()
        val sharedPref = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                viewModelScope.launch(Dispatchers.Main) {
                    callback(false, null, "Impossible de se connecter")
                }
            }
            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                viewModelScope.launch(Dispatchers.Main) {
                    if (!body.isNullOrEmpty()) {
                        try {
                            val json = JSONObject(body)

                            val token = json.optString("token", "")
                            val userObj = json.optJSONObject("user")
                            val role = userObj?.optString("role")
                            val userId = userObj?.optString("id") // Extract from user object
                            val firstName = userObj?.optString("firstName")
                            val lastName = userObj?.optString("lastName")
                            val email = userObj?.optString("email")
                            val phone = userObj?.optString("phone")

                            if (token.isNotEmpty()) {
                                sharedPref.edit()
                                    .putString("jwt_token", token)
                                    .putString("user_id", userId) // Save correct userId
                                    .apply()
                            }



                            if (!role.isNullOrEmpty()) {
                                sharedPref.edit()
                                    .putString("user_firstName", firstName)
                                    .putString("user_lastName", lastName)
                                    .putString("email", email)
                                    .putString("phone", phone)
                                    .apply()
                                callback(true, role, null)  // login réussi
                            } else {
                                callback(false, null, "Rôle manquant dans la réponse")
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                            callback(false, null, "Réponse serveur invalide: $body")
                        }
                    } else {
                        callback(false, null, "Aucune réponse du serveur")
                    }
                }
            }




        })
    }

    // Register
    fun register(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        password: String,
        callback: (success: Boolean, message: String?) -> Unit
    ) {
        val client = OkHttpClient()
        val json = JSONObject().apply {
            put("firstName", firstName)
            put("lastName", lastName)
            put("email", email)
            put("phone", phone)
            put("password", password)
            put("role", "client") // ou "hotelier"
        }

        val body = RequestBody.create("application/json".toMediaTypeOrNull(), json.toString())

        val request = Request.Builder()
            .url("$BASE_URL/auth/register")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("AuthViewModel", "❌ Échec réseau: ${e.message}", e)
                viewModelScope.launch(Dispatchers.Main) {
                    callback(false, "Vérifie la connexion Internet")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                viewModelScope.launch(Dispatchers.Main) {
                    if (response.isSuccessful && body != null) {
                        callback(true, null)
                    } else {
                        val errorMsg = try {
                            JSONObject(body ?: "{}").optString("error", "Erreur serveur")
                        } catch (e: Exception) {
                            "Erreur inconnue"
                        }
                        callback(false, errorMsg)
                    }
                }
            }
        })
    }
}
