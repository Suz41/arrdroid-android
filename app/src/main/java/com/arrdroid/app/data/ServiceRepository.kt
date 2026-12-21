package com.arrdroid.app.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.reflect.Type

const val PREFS_NAME = "arrdroid_prefs"
const val KEY_SERVICES = "services"

/**
 * Persists and loads the list of configured services using SharedPreferences + Gson.
 */
class ServiceRepository(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val serviceListType: Type = object : TypeToken<List<Service>>() {}.type

    suspend fun getServices(): List<Service> = withContext(Dispatchers.Default) {
        val json = prefs.getString(KEY_SERVICES, null)
        if (json.isNullOrBlank()) emptyList()
        else gson.fromJson(json, serviceListType) ?: emptyList()
    }

    suspend fun saveServices(services: List<Service>) = withContext(Dispatchers.Default) {
        val json = gson.toJson(services)
        prefs.edit().putString(KEY_SERVICES, json).apply()
    }

    suspend fun addService(service: Service) = withContext(Dispatchers.Default) {
        val current = getServices()
        val updated = current + service
        saveServices(updated)
    }

    suspend fun updateService(service: Service) = withContext(Dispatchers.Default) {
        val current = getServices()
        val updated = current.map { if (it.id == service.id) service else it }
        saveServices(updated)
    }

    suspend fun deleteService(id: String) = withContext(Dispatchers.Default) {
        val current = getServices()
        val updated = current.filter { it.id != id }
        saveServices(updated)
    }
}
