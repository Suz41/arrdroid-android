package com.arrdroid.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arrdroid.app.data.ApiFactory
import com.arrdroid.app.data.Service
import com.arrdroid.app.data.ServiceRepository
import com.arrdroid.app.data.ServiceStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: ServiceRepository
) : ViewModel() {

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadServices() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val list = repository.getServices()
                _services.value = list
                refreshAll(list)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun refreshAll(services: List<Service>) {
        viewModelScope.launch {
            for (service in services) {
                try {
                    refreshService(service)
                } catch (e: Exception) {
                    // continue with other services
                }
            }
        }
    }

    fun refreshService(service: Service) {
        viewModelScope.launch {
            val updated = service.copy(status = ServiceStatus.CONNECTING)
            updateServiceInList(updated)

            try {
                val api = ApiFactory.forType(service.type)
                val status = api.checkHealth(service)
                var stats = ServiceStats()
                if (status == ServiceStatus.ONLINE) {
                    stats = api.fetchStats(service)
                }
                val finalService = updated.copy(
                    status = status,
                    stats = stats,
                    lastChecked = System.currentTimeMillis()
                )
                updateServiceInList(finalService)
                repository.updateService(finalService)
            } catch (e: Exception) {
                val failed = updated.copy(status = ServiceStatus.OFFLINE)
                updateServiceInList(failed)
                repository.updateService(failed)
            }
        }
    }

    private fun updateServiceInList(service: Service) {
        val current = _services.value
        val index = current.indexOfFirst { it.id == service.id }
        if (index >= 0) {
            val updated = current.toMutableList()
            updated[index] = service
            _services.value = updated
        }
    }

    fun addService(service: Service) {
        viewModelScope.launch {
            repository.addService(service)
            val current = _services.value
            _services.value = current + service
        }
    }

    fun updateService(service: Service) {
        viewModelScope.launch {
            repository.updateService(service)
            val current = _services.value
            val index = current.indexOfFirst { it.id == service.id }
            if (index >= 0) {
                val updated = current.toMutableList()
                updated[index] = service
                _services.value = updated
            }
        }
    }

    fun deleteService(id: String) {
        viewModelScope.launch {
            repository.deleteService(id)
            _services.value = _services.value.filter { it.id != id }
        }
    }
}
