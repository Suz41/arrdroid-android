package com.arrdroid.app.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Seerr API implementation.
 * GET /api/v1/status -> overview counts
 * GET /api/v1/request -> pending requests
 */
class SeerrApi : ArrApi {
    override suspend fun checkHealth(service: Service): ServiceStatus {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiGet(service, "/api/v1/status")
                if (response.isSuccessful) ServiceStatus.ONLINE else ServiceStatus.OFFLINE
            } catch (e: Exception) {
                ServiceStatus.OFFLINE
            }
        }
    }

    override suspend fun fetchStats(service: Service): ServiceStats {
        return withContext(Dispatchers.IO) {
            var pending = 0
            try {
                val statusResp = apiGet(service, "/api/v1/status")
                if (statusResp.isSuccessful) {
                    val body = statusResp.body?.string() ?: ""
                    val json = JsonParser.parseString(body).asJsonObject
                    // Seerr status returns counts like { movie: {...}, tv: {...} }
                    pending = json.get("pending").asInt
                }
            } catch (e: Exception) {
                // ignore
            }
            ServiceStats(pendingRequests = pending)
        }
    }
}
