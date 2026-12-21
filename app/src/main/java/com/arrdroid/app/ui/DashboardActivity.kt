package com.arrdroid.app.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.arrdroid.app.R
import com.arrdroid.app.data.Service
import com.arrdroid.app.data.ServiceStatus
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

        viewModel = ViewModelProvider(this)[DashboardViewModel::class.java]

        adapter = ServiceAdapter(
            onRefresh = { viewModel.refreshService(it) },
            onEdit = { startServiceEditScreen(it) },
            onDelete = { viewModel.deleteService(it.id) }
        )
        binding.servicesList.adapter = adapter

        binding.fabAdd.setOnClickListener {
            startServiceEditScreen(null)
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadServices()
            binding.swipeRefresh.isRefreshing = false
        }

        viewModel.services.observe(this) { services ->
            adapter.submitList(services)
            binding.emptyView.visibility = if (services.isEmpty()) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }
        }

        viewModel.error.observe(this) { msg ->
            if (msg.isNotNullOrBlank()) {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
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
        viewModel.loadServices()
    }

    /** Simple adapter for the service list. */
    private inner class ServiceAdapter(
        private val onRefresh: (Service) -> Unit,
        private val onEdit: (Service) -> Unit,
        private val onDelete: (Service) -> Unit
    ) : ListAdapter<Service, ServiceAdapter.ViewHolder>(ServiceDiffCallback()) {

        override fun onCreateViewHolder(parent: RecyclerView.ViewGroup, viewType: Int): ViewHolder {
            val itemBinding = ItemServiceBinding.inflate(layoutInflater, parent, false)
            return ViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        inner class ViewHolder(private val binding: ItemServiceBinding) :
            RecyclerView.ViewHolder(binding.root) {

            fun bind(service: Service) {
                binding.tvName.text = service.name
                binding.tvType.text = resources.getString(service.type.displayNameRes)
                binding.statusChip.text = resources.getString(service.statusTextRes())
                binding.statusChip.setChipBackgroundColor(
                    ColorStateList.valueOf(ContextCompat.getColor(this@DashboardActivity, service.statusColorRes()))
                )

                val statsText = when (service.type) {
                    ServiceType.RADARR -> resources.getString(R.string.movie_count, service.stats.movieCount)
                    ServiceType.SONARR -> resources.getString(R.string.series_count, service.stats.seriesCount)
                    ServiceType.TRANSMISSION -> resources.getString(R.string.active_downloads, service.stats.activeDownloads)
                    ServiceType.SEERR -> resources.getString(R.string.pending_requests, service.stats.pendingRequests)
                    ServiceType.FLARESOLVER -> resources.getString(R.string.online)
                }
                binding.tvStats.text = statsText

                binding.btnRefresh.setOnClickListener { onRefresh(service) }
                binding.btnEdit.setOnClickListener { onEdit(service) }
                binding.btnDelete.setOnClickListener { onDelete(service) }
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
