package com.example.byosync_merchant.merchant.utility

import android.content.Context
import android.media.MediaPlayer
import com.example.byosync_merchant.R

object SoundPlayer {
    private var mediaPlayer: MediaPlayer? = null

    fun playPaymentSuccessSound(context: Context) {
        stop()
        mediaPlayer = MediaPlayer.create(context, R.raw.payment_success)
        mediaPlayer?.setOnCompletionListener {
            stop()
        }
        mediaPlayer?.start()
    }

    private fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
