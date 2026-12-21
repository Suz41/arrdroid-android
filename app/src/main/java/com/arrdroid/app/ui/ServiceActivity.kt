package com.arrdroid.app.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.arrdroid.app.R
import com.arrdroid.app.data.Service
import com.arrdroid.app.data.ServiceRepository
import com.arrdroid.app.data.ServiceType
import com.arrdroid.app.databinding.ActivityServiceBinding
import kotlinx.coroutines.launch

class ServiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceBinding
    private val repository by lazy { ServiceRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val serviceId = intent.getStringExtra("service_id").orEmpty()
        val isEdit = serviceId.isNotEmpty()

        if (isEdit) {
            lifecycleScope.launch {
                val service = repository.getServices().firstOrNull { it.id == serviceId }
                if (service != null) populateForm(service)
            }
        }

        binding.btnSave.setOnClickListener { saveService(isEdit, serviceId) }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun populateForm(service: Service) {
        binding.etName.setText(service.name)
        binding.etHostPort.setText(
            if (service.host.contains("://")) service.host else "${service.host}:${service.port}"
        )
        binding.etApiKey.setText(service.apiKey)
        binding.etUsername.setText(service.username)
        binding.etPassword.setText(service.password)

        val radio = when (service.type) {
            ServiceType.RADARR -> binding.rbRadarr
            ServiceType.SONARR -> binding.rbSonarr
            ServiceType.SEERR -> binding.rbSeerr
            ServiceType.TRANSMISSION -> binding.rbTransmission
            ServiceType.FLARESOLVER -> binding.rbFlareSolverr
        }
        radio.isChecked = true
    }

    private fun saveService(isEdit: Boolean, serviceId: String) {
        val name = binding.etName.text?.toString()?.trim().orEmpty()
        val hostPort = binding.etHostPort.text?.toString()?.trim().orEmpty()
        val apiKey = binding.etApiKey.text?.toString()?.trim().orEmpty()
        val username = binding.etUsername.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString()?.trim().orEmpty()

        if (name.isBlank() || hostPort.isBlank()) {
            Toast.makeText(this, "Please fill in the service name and host", Toast.LENGTH_LONG).show()
            return
        }

        val (host, port) = parseHostPort(hostPort)
        if (host.isBlank()) {
            Toast.makeText(this, "Enter a valid host address", Toast.LENGTH_LONG).show()
            return
        }

        val selectedType = when (binding.rgServiceType.checkedRadioButtonId) {
            R.id.rbRadarr -> ServiceType.RADARR
            R.id.rbSonarr -> ServiceType.SONARR
            R.id.rbSeerr -> ServiceType.SEERR
            R.id.rbTransmission -> ServiceType.TRANSMISSION
            R.id.rbFlareSolverr -> ServiceType.FLARESOLVER
            else -> ServiceType.RADARR
        }

        lifecycleScope.launch {
            val existing = if (isEdit) {
                repository.getServices().firstOrNull { it.id == serviceId }
            } else null

            val service = Service(
                id = existing?.id ?: serviceId.ifBlank { java.util.UUID.randomUUID().toString() },
                name = name,
                type = selectedType,
                host = host,
                port = port,
                apiKey = apiKey,
                username = username,
                password = password,
                enabled = existing?.enabled ?: true,
                status = existing?.status ?: com.arrdroid.app.data.ServiceStatus.UNKNOWN,
                stats = existing?.stats ?: com.arrdroid.app.data.ServiceStats(),
                lastChecked = existing?.lastChecked ?: 0L
            )

            if (isEdit) repository.updateService(service) else repository.addService(service)
            Toast.makeText(this@ServiceActivity, "Service saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun parseHostPort(input: String): Pair<String, Int> {
        val value = input.trim().removeSuffix("/")
        val schemePrefix = when {
            value.startsWith("https://", ignoreCase = true) -> "https://"
            value.startsWith("http://", ignoreCase = true) -> "http://"
            else -> ""
        }
        val withoutScheme = value.removePrefix(schemePrefix)
        val hostPart = withoutScheme.substringBeforeLast(':', missingDelimiterValue = withoutScheme)
        val portPart = withoutScheme.substringAfterLast(':', missingDelimiterValue = "")
        val port = portPart.toIntOrNull() ?: ServiceType.RADARR.defaultPort
        val host = if (schemePrefix.isNotEmpty()) "$schemePrefix$hostPart" else hostPart
        return host to port
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
