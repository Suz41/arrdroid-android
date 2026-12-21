package com.arrdroid.app.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.arrdroid.app.R
import com.arrdroid.app.data.Service
import com.arrdroid.app.data.ServiceRepository
import com.arrdroid.app.data.ServiceStats
import com.arrdroid.app.data.ServiceType
import com.arrdroid.app.databinding.ActivityDashboardBinding
import com.arrdroid.app.databinding.ItemServiceBinding
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var viewModel: DashboardViewModel
    private lateinit var adapter: ServiceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(ServiceRepository(applicationContext)) as T
            }
        }
        viewModel = ViewModelProvider(this, factory)[DashboardViewModel::class.java]

        adapter = ServiceAdapter(
            onRefresh = { viewModel.refreshService(it) },
            onEdit = { startServiceEditScreen(it) },
            onDelete = { viewModel.deleteService(it.id) }
        )
        binding.servicesList.adapter = adapter

        binding.fabAdd.setOnClickListener { startServiceEditScreen(null) }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadServices()
            binding.swipeRefresh.isRefreshing = false
        }

        lifecycleScope.launch {
            viewModel.services.collect { services ->
                adapter.submitList(services)
                binding.emptyView.root.visibility =
                    if (services.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        lifecycleScope.launch {
            viewModel.error.collect { message ->
                if (!message.isNullOrBlank()) {
                    Toast.makeText(this@DashboardActivity, message, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel.loadServices()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.dashboard_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_refresh -> {
            viewModel.loadServices()
            true
        }
        R.id.action_settings -> {
            startActivity(Intent(this, SettingsActivity::class.java))
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    private fun startServiceEditScreen(service: Service?) {
        val intent = Intent(this, ServiceActivity::class.java).apply {
            putExtra("service_id", service?.id ?: "")
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) viewModel.loadServices()
    }

    private inner class ServiceAdapter(
        private val onRefresh: (Service) -> Unit,
        private val onEdit: (Service) -> Unit,
        private val onDelete: (Service) -> Unit
    ) : ListAdapter<Service, ServiceAdapter.ViewHolder>(ServiceDiffCallback()) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val itemBinding = ItemServiceBinding.inflate(layoutInflater, parent, false)
            return ViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        inner class ViewHolder(private val itemBinding: ItemServiceBinding) :
            RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(service: Service) {
                itemBinding.tvName.text = service.name
                itemBinding.tvType.text = resources.getString(service.type.displayNameRes)
                itemBinding.statusChip.text = resources.getString(service.statusTextRes())
                itemBinding.statusChip.setChipBackgroundColor(
                    ColorStateList.valueOf(
                        ContextCompat.getColor(this@DashboardActivity, service.statusColorRes())
                    )
                )

                itemBinding.tvStats.text = when (service.type) {
                    ServiceType.RADARR -> getString(R.string.movie_count, service.stats.movieCount)
                    ServiceType.SONARR -> getString(R.string.series_count, service.stats.seriesCount)
                    ServiceType.TRANSMISSION -> getString(R.string.active_downloads, service.stats.activeDownloads)
                    ServiceType.SEERR -> getString(R.string.pending_requests, service.stats.pendingRequests)
                    ServiceType.FLARESOLVER -> getString(R.string.online)
                }

                itemBinding.btnRefresh.setOnClickListener { onRefresh(service) }
                itemBinding.btnEdit.setOnClickListener { onEdit(service) }
                itemBinding.btnDelete.setOnClickListener { onDelete(service) }
            }
        }
    }

    private class ServiceDiffCallback : DiffUtil.ItemCallback<Service>() {
        override fun areItemsTheSame(oldItem: Service, newItem: Service): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Service, newItem: Service): Boolean =
            oldItem == newItem
    }
}
