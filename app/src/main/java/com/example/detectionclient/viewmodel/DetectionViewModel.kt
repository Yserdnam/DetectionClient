package com.example.detectionclient.viewmodel

import androidx.lifecycle.*
import com.example.detectionclient.model.Detection
import com.example.detectionclient.repository.FirebaseRepository
import java.time.LocalDate
import java.util.Date
import com.example.detectionclient.model.Settings

class DetectionViewModel : ViewModel() {
    private val repo = FirebaseRepository()

    private val _detections = MutableLiveData<List<Detection>>()
    val detections: LiveData<List<Detection>> get() = _detections
    private val _recentDetections = MutableLiveData<List<Detection>>()

    val recentDetections: LiveData<List<Detection>> get() = _recentDetections

    fun loadDetections() {
        repo.getDetections { list -> _detections.postValue(list) }
    }

    fun loadDetectionsFiltered(startDate: Date, endDate: Date) {
        repo.getDetectionsFiltered(startDate, endDate) { list ->
            _detections.postValue(list)
        }
    }

    fun loadLastDetections(limit: Int = 5) {
        repo.getLastDetections(limit) { list ->
            _recentDetections.postValue(list)
        }
    }

    // ✅ Nouvelle méthode temps réel
    fun observeLastDetections(limit: Int = 5) {
        repo.observeLastDetections(limit) { list ->
            _recentDetections.postValue(list)
        }
    }
}
