package com.arrdroid.app.ui

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.arrdroid.app.R
import com.arrdroid.app.data.Service
import com.arrdroid.app.data.ServiceType
import com.arrdroid.app.databinding.ActivityServiceBinding
import com.arrdroid.app.data.ServiceRepository
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ServiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceBinding
    private val repository = ServiceRepository(applicationContext)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val serviceId = intent.getStringExtra("service_id") ?: ""
        val isEdit = serviceId.isNotEmpty()

        if (isEdit) {
            lifecycleScope.launchWhenStarted {
                val services = repository.getServices()
                val service = services.firstOrNull { it.id == serviceId }
                if (service != null) populateForm(service)
            }
        }

        binding.btnSave.setOnClickListener {
            saveService(isEdit, serviceId)
        }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun populateForm(service: Service) {
        binding.etName.setText(service.name)
        binding.etHostPort.text = service.host.takeIf { it.contains(":") }?.let { "$it:${service.port}" } ?: service.host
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
        val name = binding.etName.text?.toString().trim()
        val hostPort = binding.etHostPort.text?.toString().trim()
        val apiKey = binding.etApiKey.text?.toString().trim()
        val username = binding.etUsername.text?.toString().trim()
        val password = binding.etPassword.text?.toString().trim()

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(hostPort) || TextUtils.isEmpty(apiKey)) {
            Toast.makeText(this, "Please fill in name, host:port, and API key", Toast.LENGTH_LONG).show()
            return
        }

        val (host, port) = parseHostPort(hostPort)

        val selectedType = when (binding.rgServiceType.checkedRadioButtonId) {
            R.id.rbRadarr -> ServiceType.RADARR
            R.id.rbSonarr -> ServiceType.SONARR
            R.id.rbSeerr -> ServiceType.SEERR
            R.id.rbTransmission -> ServiceType.TRANSMISSION
            R.id.rbFlareSolverr -> ServiceType.FLARESOLVER
            else -> ServiceType.RADARR
        }

        val service = if (isEdit) {
            Service(
                id = serviceId,
                name = name,
                type = selectedType,
                host = host,
                port = port,
                apiKey = apiKey,
                username = username,
                password = password,
                enabled = true
            )
        } else {
            Service(
                name = name,
                type = selectedType,
                host = host,
                port = port,
                apiKey = apiKey,
                username = username,
                password = password,
                enabled = true
            )
        }

        lifecycleScope.launchWhenStarted {
            if (isEdit) {
                repository.updateService(service)
            } else {
                repository.addService(service)
            }
            Toast.makeText(this@ServiceActivity, "Service saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun parseHostPort(input: String): Pair<String, Int> {
        val parts = input.split(":")
        val host = parts[0]
        val port = if (parts.size > 1) parts[1].toIntOrNull() ?: 7878 else 7878
        return Pair(host, port)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
