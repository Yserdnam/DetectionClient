package com.example.detectionclient.view

import android.content.Intent
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.detectionclient.R
import com.example.detectionclient.model.Detection
import com.example.detectionclient.view.DetectionDetailActivity
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class DetectionAdapter :
    ListAdapter<Detection, DetectionAdapter.DetectionViewHolder>(DetectionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DetectionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_detection, parent, false)
        return DetectionViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: DetectionViewHolder, position: Int) {
        val detection = getItem(position)
        holder.bind(detection)
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetectionDetailActivity::class.java)
            intent.putExtra("detection", detection)
            holder.itemView.context.startActivity(intent)
        }
    }

    class DetectionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val txtDatetime: TextView = itemView.findViewById(R.id.txtDatetime)
        private val txtVideoUrl: TextView = itemView.findViewById(R.id.txtVideoUrl)
        private val txtDuration: TextView = itemView.findViewById(R.id.txtDuration)

        @RequiresApi(Build.VERSION_CODES.O)
        fun bind(detection: Detection) {
            // Conversion de la chaîne en LocalDateTime
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val dateTime = LocalDateTime.parse(detection.dateTime, inputFormatter)

            // Format français souhaité
            val outputFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy 'à' HH:mm:ss", Locale("fr", "FR"))
            txtDatetime.text = dateTime.format(outputFormatter)
            txtDuration.text = "Durée: ${detection.duration}s"

            if(detection.status.equals("recording")) txtVideoUrl.text = " en enregistrement..."
            else if(detection.status.equals("uploading")) txtVideoUrl.text = " en téleversement vers DropBox"
            else if(detection.status.equals("completed")) txtVideoUrl.text = detection.videoUrl
            else txtVideoUrl.text = " erreur : ${detection.status}"
        }
    }

    class DetectionDiffCallback : DiffUtil.ItemCallback<Detection>() {
        override fun areItemsTheSame(oldItem: Detection, newItem: Detection) =
            oldItem.timestamp == newItem.timestamp

        override fun areContentsTheSame(oldItem: Detection, newItem: Detection) =
            oldItem == newItem
    }
}