package com.example.detectionclient.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Detection(
    val timestamp: Long = 0,
    val dateTime: String = "",
    val duration: Int = 0,
    val status: String = "",
    val videoUrl: String = ""
) : Parcelable