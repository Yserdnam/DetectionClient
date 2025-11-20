package com.example.detectionclient.repository

import com.google.firebase.database.*
import com.example.detectionclient.model.Detection
import com.example.detectionclient.model.Settings
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class FirebaseRepository {
    private val db = FirebaseDatabase.getInstance().reference

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    fun getDetectionsFiltered(
        startDate: Date,
        endDate: Date,
        onResult: (List<Detection>) -> Unit
    ) {
        db.child("detections").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val detections = snapshot.children.mapNotNull { it.getValue(Detection::class.java) }
                    .filter { detection ->
                        try {
                            val detectionDate = dateFormat.parse(detection.dateTime)
                            detectionDate != null &&
                                    !detectionDate.before(startDate) &&
                                    !detectionDate.after(endDate)
                        } catch (e: Exception) {
                            false
                        }
                    }
                    .sortedByDescending { it.timestamp }

                onResult(detections)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun getLastDetections(limit: Int = 5, onResult: (List<Detection>) -> Unit) {
        db.child("detections").orderByChild("timestamp").limitToLast(limit)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val detections = snapshot.children.mapNotNull { it.getValue(Detection::class.java) }
                        .sortedByDescending { it.timestamp } // ordre décroissant
                    onResult(detections)
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    fun observeLastDetections(limit: Int = 5, onUpdate: (List<Detection>) -> Unit) {
        val ref = FirebaseDatabase.getInstance().getReference("detections")
        ref.orderByChild("timestamp")
            .limitToLast(limit)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Detection>()
                    for (child in snapshot.children) {
                        val detection = child.getValue(Detection::class.java)
                        detection?.let { list.add(it) }
                    }
                    onUpdate(list.sortedByDescending { it.timestamp })
                }

                override fun onCancelled(error: DatabaseError) {
                    // Log ou callback erreur
                }
            })
    }



    fun getDetections(onResult: (List<Detection>) -> Unit) {
        db.child("detections").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val detections = snapshot.children.mapNotNull { it.getValue(Detection::class.java) }
                onResult(detections.sortedByDescending { it.timestamp })
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun getSettings(onResult: (Settings?) -> Unit) {
        db.child("settings").get().addOnSuccessListener {
            onResult(it.getValue(Settings::class.java))
        }
    }

    fun observeSettings(onResult: (Settings) -> Unit) {
        db.child("settings").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val settings = snapshot.getValue(Settings::class.java)
                if (settings != null) {
                    onResult(settings)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Log error si besoin
            }
        })
    }


    /**
     * Met à jour uniquement active, dureeVideo et schedules
     * Si schedules n'existe pas encore → il est créé
     */
    suspend fun updateSettings(settings: Settings) {
        val updates = mutableMapOf<String, Any>(
            "dureeVideo" to settings.dureeVideo,
            "active" to settings.active
        )

        // si schedules est présent (même liste vide), on l'enregistre
        if (settings.schedules != null) {
            updates["schedules"] = settings.schedules!!
        }

        db.child("settings").updateChildren(updates).await()
    }

}
