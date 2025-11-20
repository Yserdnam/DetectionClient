package com.example.detectionclient.model

data class Schedule(
    val startTime: String = "", // "21:00"
    val endTime: String = "",    // "05:00"
    val active: Boolean = true
)