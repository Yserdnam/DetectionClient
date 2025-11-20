package com.example.detectionclient.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Switch
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.detectionclient.R
import com.example.detectionclient.model.Schedule

class ScheduleAdapter(
    private val schedules: MutableList<Schedule>,
    private val onDelete: (Int) -> Unit,
    private val onToggle: (Int, Boolean) -> Unit
) : RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder>() {

    inner class ScheduleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtSchedule: TextView = itemView.findViewById(R.id.txtSchedule)
        val switchActive: Switch = itemView.findViewById(R.id.switchScheduleActive)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_schedule, parent, false)
        return ScheduleViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        val schedule = schedules[position]
        holder.txtSchedule.text = "${schedule.startTime} - ${schedule.endTime}"
        holder.switchActive.isChecked = schedule.active

        holder.switchActive.setOnCheckedChangeListener { _, isChecked ->
            onToggle(position, isChecked)
        }

        holder.btnDelete.setOnClickListener { onDelete(position) }
    }

    override fun getItemCount(): Int = schedules.size
}