package com.arrdroid.app.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * FlareSolverr API implementation.
 * POST /v1 with { "cmd": "sessions.list" } -> health check
 */
class FlareSolverrApi : ArrApi {
    override suspend fun checkHealth(service: Service): ServiceStatus {
        return withContext(Dispatchers.IO) {
            try {
                val url = "${service.baseUrl()}/v1"
                val request = okhttp3.Request.Builder()
                    .url(url)
                    .post(
                        """{"cmd":"sessions.list"}""".toRequestBody("application/json".toMediaType())
                    )
                    .build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) ServiceStatus.ONLINE else ServiceStatus.OFFLINE
            } catch (e: Exception) {
                ServiceStatus.OFFLINE
            }
        }
    }

    override suspend fun fetchStats(service: Service): ServiceStats {
        return withContext(Dispatchers.IO) {
            // FlareSolverr is a proxy service; report online status only
            ServiceStats()
        }
    }
}
