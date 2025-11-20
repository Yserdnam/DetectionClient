package com.example.detectionclient

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCM_ Service"
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM_ message",remoteMessage.toString())
        // Vérifier si le message contient des données
        remoteMessage.data.isNotEmpty().let {
            Log.d("FCM_ message",remoteMessage.data.toString())
            val title = remoteMessage.data["title"] ?: "🚨 Intrusion détectée !"
            val body = remoteMessage.data["body"] ?: "Nouvelle détection"

            // Afficher la notification
            sendNotification(title, body)
        }

        // Vérifier si le message contient une notification
        remoteMessage.notification?.let {
            Log.d("FCM_ message",remoteMessage.notification.toString())
            val title = it.title ?: "🚨 Intrusion détectée !"
            val body = it.body ?: "Nouvelle détection"

            sendNotification(title, body)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Enregistrer le nouveau token sur votre serveur si nécessaire
        println("FCM_ TOKEN: $token")
        Log.d("FCM_ TOKEN",token)
    }

    private fun sendNotification(title: String, messageBody: String) {
        try {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.putExtra("title", title)
            intent.putExtra("body", messageBody)

            val pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
            )

            val channelId = "detection_channel"
            val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            // Utiliser une icône de notification valide
            val iconResId = resources.getIdentifier("ic_launcher_foreground", "drawable", packageName)
            val notificationIcon = if (iconResId != 0) iconResId else android.R.drawable.ic_dialog_alert

            val notificationBuilder = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(notificationIcon)
                .setContentTitle(title)
                .setContentText(messageBody)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Créer le canal de notification pour Android Oreo et supérieur
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "Détections d'intrusion",
                    NotificationManager.IMPORTANCE_HIGH
                )
                channel.description = "Notifications de détection d'intrusion"
                channel.enableVibration(true)
                channel.vibrationPattern = longArrayOf(0, 500, 250, 500)
                notificationManager.createNotificationChannel(channel)
            }

            // Générer un ID unique pour chaque notification
            val notificationId = System.currentTimeMillis().toInt()
            notificationManager.notify(notificationId, notificationBuilder.build())

            Log.d(TAG, "Notification affichée avec ID: $notificationId")

        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de l'envoi de la notification: ${e.message}")
        }
    }
}