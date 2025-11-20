package com.example.detectionclient.view

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.detectionclient.R
import com.example.detectionclient.model.Detection
import androidx.core.net.toUri
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class DetectionDetailActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detection_detail)

        val detection = intent.getParcelableExtra<Detection>("detection") ?: return finish()
        val playerView = findViewById<PlayerView>(R.id.playerView)

        val txtDateTime = findViewById<TextView>(R.id.txtDateTime)
        val txtDuration = findViewById<TextView>(R.id.txtDuration)
        val txtStatus = findViewById<TextView>(R.id.txtStatus)
        val txtTimestamp = findViewById<TextView>(R.id.txtTimestamp)

        // Conversion de la chaîne en LocalDateTime
        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        val dateTime = LocalDateTime.parse(detection.dateTime, inputFormatter)

        // Format français souhaité
        val outputFormatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy 'à' HH:mm:ss", Locale("fr", "FR"))
        txtDateTime.text = dateTime.format(outputFormatter)
        txtDuration.text = "Duration: ${detection.duration}s"
        txtStatus.text = "Status: ${detection.status}"
        txtTimestamp.text = "Timestamp: ${detection.timestamp}"


        // ⚡ Initialiser ExoPlayer Media3
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        // Dropbox : ?dl=0 -> ?raw=1 pour lecture directe
        val videoUrlFixed = detection.videoUrl.replace("dl=0", "raw=1")
        val mediaItem = MediaItem.fromUri(videoUrlFixed.toUri())

        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.playWhenReady = true
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }
}
