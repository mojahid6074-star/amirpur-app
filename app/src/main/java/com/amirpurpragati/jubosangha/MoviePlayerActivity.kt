package com.amirpurpragati.jubosangha

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MoviePlayerActivity : Activity() {
    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private var playbackPosition = 0L
    private var playWhenReady = true
    private var title = "Movie"
    private var url = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = intent.getStringExtra("title") ?: "Movie"
        url = intent.getStringExtra("url") ?: ""
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        val frame = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        playerView = PlayerView(this).apply {
            useController = true
            controllerShowTimeoutMs = 3500
            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
        }
        frame.addView(playerView, FrameLayout.LayoutParams(-1, -1))
        setContentView(frame)
        if (savedInstanceState != null) {
            playbackPosition = savedInstanceState.getLong("position", 0L)
            playWhenReady = savedInstanceState.getBoolean("playWhenReady", true)
        }
    }

    override fun onStart() { super.onStart(); initializePlayer() }
    override fun onStop() { saveAndRelease(); super.onStop() }

    private fun initializePlayer() {
        if (player != null || url.isBlank()) return
        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            exo.setMediaItem(MediaItem.fromUri(url))
            exo.seekTo(playbackPosition)
            exo.playWhenReady = playWhenReady
            exo.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Toast.makeText(this@MoviePlayerActivity,
                        "ভিডিও চালানো যাচ্ছে না: ${error.errorCodeName}", Toast.LENGTH_LONG).show()
                }
            })
            exo.prepare()
        }
    }

    private fun saveAndRelease() {
        player?.let {
            playbackPosition = it.currentPosition
            playWhenReady = it.playWhenReady
            it.release()
        }
        player = null
        if (::playerView.isInitialized) playerView.player = null
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong("position", player?.currentPosition ?: playbackPosition)
        outState.putBoolean("playWhenReady", player?.playWhenReady ?: playWhenReady)
        super.onSaveInstanceState(outState)
    }
}
