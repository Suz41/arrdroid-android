package com.arrdroid.app.data

/**
 * The supported arr services.
 */
enum class ServiceType(val displayNameRes: Int, val defaultPort: Int) {
    RADARR(R.string.radarr, 7878),
    SONARR(R.string.sonarr, 8989),
    SEERR(R.string.seerr, 8080),
    TRANSMISSION(R.string.transmission, 9091),
    FLARESOLVER(R.string.flaresolverr, 8191);

    companion object {
        fun fromResId(resId: Int): ServiceType {
            return values().firstOrNull { it.displayNameRes == resId } ?: RADARR
        }
    }
}

/**
 * Current connectivity state of a configured service.
 */
enum class ServiceStatus {
    ONLINE, OFFLINE, CONNECTING, UNKNOWN
}

/**
 * Statistics returned by each service type. Only the relevant fields are populated
 * depending on the [ServiceType].
 */
data class ServiceStats(
    val movieCount: Int = 0,
    val seriesCount: Int = 0,
    val activeDownloads: Int = 0,
    val pendingRequests: Int = 0,
    val uptime: String? = null,
    val version: String? = null
)

/**
 * A single configured arr service instance.
 */
data class Service(
    val id: String = java.util.UUID.randomUUID().toString(),
    var name: String = "",
    var type: ServiceType = ServiceType.RADARR,
    var host: String = "",
    var port: Int = 7878,
    var apiKey: String = "",
    var username: String = "",
    var password: String = "",
    var enabled: Boolean = true,
    var status: ServiceStatus = ServiceStatus.UNKNOWN,
    var stats: ServiceStats = ServiceStats(),
    var lastChecked: Long = 0
) {
    /** Base URL used for API calls, e.g. http://192.168.1.50:7878 */
    fun baseUrl(): String {
        return if (host.contains("://")) host else "http://$host:$port"
    }

    fun statusTextRes(): Int = when (status) {
        ServiceStatus.ONLINE -> R.string.online
        ServiceStatus.OFFLINE -> R.string.offline
        ServiceStatus.CONNECTING -> R.string.connecting
        ServiceStatus.UNKNOWN -> R.string.offline
    }

    fun statusColorRes(): Int = when (status) {
        ServiceStatus.ONLINE -> R.color.online
        ServiceStatus.OFFLINE -> R.color.offline
        ServiceStatus.CONNECTING -> R.color.connecting
        ServiceStatus.UNKNOWN -> R.color.text_secondary
    }
}
