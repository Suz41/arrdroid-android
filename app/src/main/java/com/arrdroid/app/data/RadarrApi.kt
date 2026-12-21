package com.arrdroid.app.data

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Radarr API implementation.
 * GET /api/v3/movie -> count movies
 * GET /api/v3/system/status -> version/uptime
 */
class RadarrApi : ArrApi {
    private val gson = Gson()

    override suspend fun checkHealth(service: Service): ServiceStatus {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiGet(service, "/api/v3/system/status")
                if (response.isSuccessful) ServiceStatus.ONLINE else ServiceStatus.OFFLINE
            } catch (e: Exception) {
                ServiceStatus.OFFLINE
            }
        }
    }

    override suspend fun fetchStats(service: Service): ServiceStats {
        return withContext(Dispatchers.IO) {
            var movies = 0
            var version: String? = null
            try {
                val statusResp = apiGet(service, "/api/v3/system/status")
                if (statusResp.isSuccessful) {
                    val body = statusResp.body?.string() ?: ""
                    val json = JsonParser.parseString(body).asJsonObject
                    version = json.get("version").asString
                }
                val movieResp = apiGet(service, "/api/v3/movie")
                if (movieResp.isSuccessful) {
                    val body = movieResp.body?.string() ?: ""
                    val json = JsonParser.parseString(body).asJsonObject
                    movies = json.get("totalRecords").asInt
                }
            } catch (e: Exception) {
                // ignore partial failures
            }
            ServiceStats(movieCount = movies, version = version)
        }
    }
}
