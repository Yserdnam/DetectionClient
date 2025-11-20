package com.example.detectionclient.viewmodel

import androidx.lifecycle.*
import com.example.detectionclient.model.Settings
import com.example.detectionclient.repository.FirebaseRepository
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

class SettingsViewModel : ViewModel() {
    private val repo = FirebaseRepository()
    private val _settings = MutableLiveData<Settings>()
    val settings: LiveData<Settings> get() = _settings

    fun loadSettings() {
        repo.getSettings { s -> s?.let { _settings.postValue(it) } }
    }

    fun updateSettings(newSettings: Settings) {
        viewModelScope.launch { repo.updateSettings(newSettings) }
    }

    fun observeSettings() {
        repo.observeSettings { settings ->
            _settings.postValue(settings)
        }
    }
}
