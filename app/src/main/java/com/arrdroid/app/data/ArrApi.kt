package com.arrdroid.app.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

/**
 * Unified interface each service type implements to fetch its stats and check health.
 */
interface ArrApi {
    suspend fun checkHealth(service: Service): ServiceStatus
    suspend fun fetchStats(service: Service): ServiceStats
}

/** Generic GET request with API key header (Radarr / Sonarr / Seerr). */
fun apiGet(service: Service, path: String): Response {
    val url = "${service.baseUrl()}$path"
    val request = Request.Builder()
        .url(url)
        .addHeader("X-Api-Key", service.apiKey)
        .get()
        .build()
    return ApiClient.client.newCall(request).execute()
}

/** Transmission uses session ID + RPC JSON body instead of X-Api-Key. */
fun transmissionRpc(
    service: Service,
    method: String,
    arguments: Map<String, Any?> = emptyMap()
): Response {
    val url = "${service.baseUrl()}/transmission/rpc"
    val request = Request.Builder()
        .url(url)
        .header("X-Transmission-Session-Id", "")
        .post(
            """{"method":"$method","arguments":$arguments}"""
                .toRequestBody("application/json".toMediaType())
        )
        .build()
    return ApiClient.client.newCall(request).execute()
}
