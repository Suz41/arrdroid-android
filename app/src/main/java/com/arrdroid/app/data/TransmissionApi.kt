package com.arrdroid.app.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Transmission API implementation via JSON-RPC.
 * session.get -> active download count
 */
class TransmissionApi : ArrApi {
    override suspend fun checkHealth(service: Service): ServiceStatus {
        return withContext(Dispatchers.IO) {
            try {
                val response = transmissionRpc(service, "session-get")
                if (response.isSuccessful) ServiceStatus.ONLINE else ServiceStatus.OFFLINE
            } catch (e: Exception) {
                ServiceStatus.OFFLINE
            }
        }
    }

    override suspend fun fetchStats(service: Service): ServiceStats {
        return withContext(Dispatchers.IO) {
            var active = 0
            try {
                val response = transmissionRpc(service, "session-get")
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    val json = JsonParser.parseString(body).asJsonObject
                    val args = json.get("arguments").asJsonObject
                    active = args.get("activeTorrentCount").asInt
                }
            } catch (e: Exception) {
                // ignore
            }
            ServiceStats(activeDownloads = active)
        }
    }
}
