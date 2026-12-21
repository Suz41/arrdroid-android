package com.arrdroid.app.data

/**
 * Returns the ArrApi implementation for a given service type.
 */
object ApiFactory {
    fun forType(type: ServiceType): ArrApi = when (type) {
        ServiceType.RADARR -> RadarrApi()
        ServiceType.SONARR -> SonarrApi()
        ServiceType.SEERR -> SeerrApi()
        ServiceType.TRANSMISSION -> TransmissionApi()
        ServiceType.FLARESOLVER -> FlareSolverrApi()
    }
}
