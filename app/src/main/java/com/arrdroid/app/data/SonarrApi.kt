package com.arrdroid.app.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Sonarr API implementation.
 * GET /api/v3/series -> count series
 * GET /api/v3/system/status -> version
 */
class SonarrApi : ArrApi {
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
            var series = 0
            var version: String? = null
            try {
                val statusResp = apiGet(service, "/api/v3/system/status")
                if (statusResp.isSuccessful) {
                    val body = statusResp.body?.string() ?: ""
                    val json = JsonParser.parseString(body).asJsonObject
                    version = json.get("version").asString
                }
                val seriesResp = apiGet(service, "/api/v3/series")
                if (seriesResp.isSuccessful) {
                    val body = seriesResp.body?.string() ?: ""
                    val json = JsonParser.parseString(body).asJsonObject
                    series = json.get("totalRecords").asInt
                }
            } catch (e: Exception) {
                // ignore partial failures
            }
            ServiceStats(seriesCount = series, version = version)
        }
    }
}
