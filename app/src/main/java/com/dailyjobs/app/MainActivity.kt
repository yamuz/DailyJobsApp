package com.dailyjobs.app

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var repository: JobRepository
    private lateinit var adapter: JobAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: View

    // Request POST_NOTIFICATIONS permission on Android 13+
    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Snackbar.make(
                    recyclerView,
                    getString(R.string.notification_permission_denied),
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = JobRepository(this)

        // Create notification channel immediately
        NotificationReceiver.createNotificationChannel(this)

        // Ask for notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        // Setup views
        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        val fab = findViewById<ExtendedFloatingActionButton>(R.id.fabAddJob)

        // Adapter
        adapter = JobAdapter(mutableListOf()) { job ->
            confirmDeleteJob(job)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Load existing jobs
        loadJobs()

        // FAB → show Add Job dialog
        fab.setOnClickListener {
            // Check exact alarm permission on Android 12+
            checkExactAlarmPermission {
                showAddJobDialog()
            }
        }
    }

    private fun loadJobs() {
        val jobs = repository.getAllJobs()
        adapter.setJobs(jobs)
        updateEmptyState(jobs)
    }

    private fun updateEmptyState(jobs: List<Job>) {
        if (jobs.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showAddJobDialog() {
        AddJobDialog { name, hour, minute ->
            val job = repository.addJob(name, hour, minute)
            AlarmScheduler.scheduleJob(this, job)
            adapter.setJobs(repository.getAllJobs())
            updateEmptyState(repository.getAllJobs())
            val message = getString(R.string.job_scheduled_msg, name, job.getTimeString())
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }.show(supportFragmentManager, "AddJobDialog")
    }

    private fun confirmDeleteJob(job: Job) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_job_title)
            .setMessage(getString(R.string.delete_job_message, job.name))
            .setPositiveButton(R.string.delete_button) { _, _ ->
                AlarmScheduler.cancelJob(this, job.id)
                repository.deleteJob(job.id)
                adapter.removeJob(job)
                updateEmptyState(repository.getAllJobs())
                val deleteMsg = getString(R.string.job_deleted_msg, job.name)
                Toast.makeText(this, deleteMsg, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel_button, null)
            .show()
    }

    /**
     * On Android 12 (API 31+), the app must have SCHEDULE_EXACT_ALARM permission.
     * On Android 12 (API 31-32) this is granted by default via the manifest.
     * On Android 13+ (API 33+) USE_EXACT_ALARM is auto-granted for alarm/reminder apps.
     * If for some reason it's not granted, guide user to settings.
     */
    private fun checkExactAlarmPermission(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.exact_alarm_permission_title)
                    .setMessage(R.string.exact_alarm_permission_message)
                    .setPositiveButton(R.string.open_settings) { _, _ ->
                        startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                    }
                    .setNegativeButton(R.string.skip_button) { _, _ ->
                        // Proceed anyway with inexact fallback
                        onGranted()
                    }
                    .show()
                return
            }
        }
        onGranted()
    }
}
