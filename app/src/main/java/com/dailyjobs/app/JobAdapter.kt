package com.dailyjobs.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class JobAdapter(
    private val jobs: MutableList<Job>,
    private val onDelete: (Job) -> Unit
) : RecyclerView.Adapter<JobAdapter.JobViewHolder>() {

    inner class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvJobName: TextView = itemView.findViewById(R.id.tvJobName)
        val tvJobTime: TextView = itemView.findViewById(R.id.tvJobTime)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteJob)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_job, parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = jobs[position]
        holder.tvJobName.text = job.name
        val context = holder.itemView.context
        val bell = context.getString(R.string.bell_emoji)
        holder.tvJobTime.text = context.getString(R.string.job_time_format, bell, job.getTimeString())
        holder.btnDelete.setOnClickListener { onDelete(job) }
    }

    override fun getItemCount() = jobs.size

    fun setJobs(newJobs: List<Job>) {
        jobs.clear()
        jobs.addAll(newJobs)
        notifyDataSetChanged()
    }

    fun removeJob(job: Job) {
        val index = jobs.indexOfFirst { it.id == job.id }
        if (index != -1) {
            jobs.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}
