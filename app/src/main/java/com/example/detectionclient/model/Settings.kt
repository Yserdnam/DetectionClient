package com.example.detectionclient.model

data class Settings(
    val dureeVideo: Int = 10,
    val active: Boolean = false,
    val schedules:List<Schedule> = emptyList()
)