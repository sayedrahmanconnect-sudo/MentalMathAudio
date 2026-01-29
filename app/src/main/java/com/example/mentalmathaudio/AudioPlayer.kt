package com.example.mentalmathaudio

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast

class AudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var playlist: List<String> = emptyList()
    private var currentIndex = 0
    private var isPlaying = false
    private var playbackSpeed = 1.0f
    
    var onPlaybackComplete: (() -> Unit)? = null

    fun playSequence(files: List<String>) {
        stop() // Stop any current playback
        if (files.isEmpty()) return

        playlist = files
        currentIndex = 0
        isPlaying = true
        playNext()
    }

    private fun playNext() {
        if (currentIndex >= playlist.size) {
            isPlaying = false
            onPlaybackComplete?.invoke()
            return
        }

        val filename = playlist[currentIndex]
        playFile(filename)
    }

    private fun playFile(filename: String) {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer()

        try {
            val descriptor: AssetFileDescriptor = context.assets.openFd("audio/$filename")
            mediaPlayer?.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
            descriptor.close()

            mediaPlayer?.prepare()
            
            // Set speed if supported
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val params = mediaPlayer?.playbackParams
                params?.speed = playbackSpeed
                mediaPlayer?.playbackParams = params ?: android.media.PlaybackParams().setSpeed(playbackSpeed)
            }

            mediaPlayer?.setOnCompletionListener {
                currentIndex++
                playNext() // Chain to next file
            }

            mediaPlayer?.start()
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Error playing file: $filename", e)
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, "Missing audio: $filename", Toast.LENGTH_SHORT).show()
            }
            // If file missing, skip to next to avoid hanging the app
            currentIndex++
            playNext()
        }
    }

    fun stop() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
        } catch (e: Exception) {
            // Ignore state errors
        }
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false
        currentIndex = 0
    }

    fun setSpeed(speed: Float) {
        playbackSpeed = speed
        // If currently playing, we might want to update immediate, but MediaPlayer params are tricky mid-stream usually fine
        if (mediaPlayer?.isPlaying == true && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
             try {
                 val params = mediaPlayer?.playbackParams
                 params?.speed = playbackSpeed
                 mediaPlayer?.playbackParams = params!!
             } catch (e: Exception) {
                 Log.e("AudioPlayer", "Error changing speed", e)
             }
        }
    }
}
