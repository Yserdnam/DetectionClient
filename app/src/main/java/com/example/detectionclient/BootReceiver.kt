package com.example.detectionclient

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Appareil redémarré - Réabonnement aux topics")
            // Se réabonner au topic au démarrage
            FirebaseMessaging.getInstance().subscribeToTopic("detections")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d("FCM_ BootReceiver", "Réabonnement réussi")
                    } else {
                        Log.e("FCM_ BootReceiver", "Erreur réabonnement: ${task.exception}")
                    }
                }
        }
    }
}