package com.example.detectionclient.view

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.detectionclient.R
import com.example.detectionclient.viewmodel.DetectionViewModel
import java.util.*

class DetectionListActivity : AppCompatActivity() {

    private val viewModel: DetectionViewModel by viewModels()
    private lateinit var adapter: DetectionAdapter

    private var currentStartDate: Date? = null
    private var currentEndDate: Date? = null

    private lateinit var txtFilterInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detection_list)

        txtFilterInfo = findViewById(R.id.txtFilterInfo)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = DetectionAdapter()
        recyclerView.adapter = adapter

        val btnFilter = findViewById<Button>(R.id.btnFilter)
        val btnReset = findViewById<Button>(R.id.btnResetFilter)

        viewModel.detections.observe(this) { detections ->
            adapter.submitList(detections)
        }

        // Filtrer par dates
        btnFilter.setOnClickListener { showDoubleDatePicker() }

        // Réinitialiser le filtre
        btnReset.setOnClickListener {
            currentStartDate = null
            currentEndDate = null
            txtFilterInfo.text = "Filtre : aucun"
            viewModel.loadDetections() // recharge toutes les détections
        }

        // Charger toutes les détections par défaut
        viewModel.loadDetections()
    }

    private fun showDoubleDatePicker() {
        val calendar = Calendar.getInstance()

        // Start date picker
        val dpStart = DatePickerDialog(this,
            { _, year, month, day ->
                val startCal = Calendar.getInstance()
                startCal.set(year, month, day, 0, 0, 0)
                val startDate = startCal.time

                // End date picker
                val dpEnd = DatePickerDialog(this,
                    { _, y, m, d ->
                        val endCal = Calendar.getInstance()
                        endCal.set(y, m, d, 23, 59, 59)
                        val endDate = endCal.time

                        // Mettre à jour les dates courantes
                        currentStartDate = startDate
                        currentEndDate = endDate

                        // Affiche le filtre appliqué
                        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        txtFilterInfo.text = "Filtre : ${sdf.format(startDate)} → ${sdf.format(endDate)}"

                        // Charger les données filtrées
                        viewModel.loadDetectionsFiltered(startDate, endDate)
                    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
                )
                dpEnd.setTitle("Sélectionnez la date de fin")
                dpEnd.show()

            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
        )
        dpStart.setTitle("Sélectionnez la date de début")
        dpStart.show()
    }
}