package com.dailyjobs.app

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class JobRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("daily_jobs_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_JOBS = "jobs"
        private const val KEY_NEXT_ID = "next_id"
    }

    fun getAllJobs(): List<Job> {
        val json = prefs.getString(KEY_JOBS, null) ?: return emptyList()
        val type = object : TypeToken<List<Job>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun addJob(name: String, hour: Int, minute: Int): Job {
        val jobs = getAllJobs().toMutableList()
        val id = prefs.getInt(KEY_NEXT_ID, 1)
        val job = Job(id, name, hour, minute)
        jobs.add(job)
        saveJobs(jobs)
        prefs.edit().putInt(KEY_NEXT_ID, id + 1).apply()
        return job
    }

    fun deleteJob(id: Int) {
        val jobs = getAllJobs().toMutableList()
        jobs.removeAll { it.id == id }
        saveJobs(jobs)
    }

    private fun saveJobs(jobs: List<Job>) {
        prefs.edit().putString(KEY_JOBS, gson.toJson(jobs)).apply()
    }
}
