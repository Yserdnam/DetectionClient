package com.example.detectionclient

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.detectionclient.view.DetectionAdapter
import com.example.detectionclient.view.DetectionListActivity
import com.example.detectionclient.view.SettingsActivity
import com.example.detectionclient.viewmodel.DetectionViewModel
import com.example.detectionclient.viewmodel.SettingsViewModel
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    private val viewModelDetection: DetectionViewModel by viewModels()
    private val viewModelSettings: SettingsViewModel by viewModels()

    private lateinit var adapter: DetectionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Vérifier les permissions de notification pour Android 13+
        checkNotificationPermission()

        // S'abonner au topic "detections"
        FirebaseMessaging.getInstance().subscribeToTopic("detections")
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FCM_","Abonné aux notifications de détection ✅")
                Toast.makeText(this,"Abonné aux notifications de détection ✅",Toast.LENGTH_LONG).show()
            } else {
                Log.d("FCM_","Erreur d'abonnement: ${task.exception?.message}")
                Toast.makeText(this,"Erreur d'abonnement: ${task.exception?.message}",Toast.LENGTH_LONG).show()
            }
        }

        val btnHistory = findViewById<Button>(R.id.btnHistory)
        val btnSettings = findViewById<Button>(R.id.btnSettings)

        btnHistory.setOnClickListener {
            startActivity(Intent(this, DetectionListActivity::class.java))
        }
        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        //Status Système
        val txtStatus = findViewById<TextView>(R.id.txtStatus)
        // Clique sur le TextView pour aller vers les paramètres
        txtStatus.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        viewModelSettings.observeSettings()
        viewModelSettings.settings.observe(this) { settings ->
            if (settings == null) {
                txtStatus.text = "⚠️ Paramètres non trouvés"
                return@observe
            }

            if (settings.active) {
                txtStatus.text = "✅ Surveillance Active Permanent"
                txtStatus.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_light))
            } else {
                if (!settings.schedules.isEmpty()) {
                    // Mode automatique : on affiche les schedules
                    val schedulesText = settings.schedules.joinToString("\n") { s ->
                        if(s.active) "${s.startTime} → ${s.endTime}" else ""
                    }
                    if(schedulesText.isEmpty()) {
                        txtStatus.text = "❌ Surveillance Désactivée"
                        txtStatus.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_red_light))
                    }
                    else {
                        txtStatus.text = "✅ Surveillance Active entre : \n$schedulesText"
                        txtStatus.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_light))
                    }
                } else {
                    txtStatus.text = "❌ Surveillance Désactivée"
                    txtStatus.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_red_light))
                }
            }
        }


        //Detections Récents
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewRecent)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = DetectionAdapter()
        recyclerView.adapter = adapter

        viewModelDetection.recentDetections.observe(this) { list ->
            adapter.submitList(list)
        }

        viewModelDetection.observeLastDetections()

    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    android.Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }
}
