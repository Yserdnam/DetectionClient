package com.example.detectionclient.view

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.detectionclient.R
import com.example.detectionclient.model.Schedule
import com.example.detectionclient.model.Settings
import com.example.detectionclient.viewmodel.SettingsViewModel
import android.app.TimePickerDialog
import android.util.Log
import android.widget.Toast

class SettingsActivity : AppCompatActivity() {
    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var adapter: ScheduleAdapter
    private val schedules = mutableListOf<Schedule>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val recycler = findViewById<RecyclerView>(R.id.recyclerSchedules)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = ScheduleAdapter(
            schedules,
            onDelete = { index ->
                schedules.removeAt(index)
                adapter.notifyItemRemoved(index)
            },
            onToggle = { index, isActive ->
                val old = schedules[index]
                schedules[index] = old.copy(active = isActive)
                adapter.notifyItemChanged(index)
            }
        )
        recycler.adapter = adapter

        // Ajouter planification
        findViewById<Button>(R.id.btnAddSchedule).setOnClickListener {
            pickTimeRange()
        }

        // Sauvegarder
        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val duree = findViewById<EditText>(R.id.inputDuree).text.toString().toIntOrNull() ?: 10
            val active = findViewById<Switch>(R.id.switchActive).isChecked
            val newSettings = Settings(
                dureeVideo = duree,
                active = active,
                schedules = schedules
            )
            viewModel.updateSettings(newSettings)
            Toast.makeText(this,"Modification Enregistrée ✅", Toast.LENGTH_LONG).show()
            finish()
        }

        // Charger settings
        viewModel.settings.observe(this) { settings ->
            findViewById<EditText>(R.id.inputDuree).setText(settings.dureeVideo.toString())
            findViewById<Switch>(R.id.switchActive).isChecked = settings.active
            schedules.clear()
            schedules.addAll(settings.schedules)
            adapter.notifyDataSetChanged()
        }

        viewModel.loadSettings()
    }

    private fun pickTimeRange() {
        var startTime = ""
        var endTime = ""

        TimePickerDialog(this, { _, hour, minute ->
            startTime = String.format("%02d:%02d", hour, minute)

            TimePickerDialog(this, { _, h, m ->
                endTime = String.format("%02d:%02d", h, m)
                schedules.add(Schedule(startTime, endTime, true))
                adapter.notifyItemInserted(schedules.size - 1)
            }, 12, 0, true).show()

        }, 21, 0, true).show()
    }
}