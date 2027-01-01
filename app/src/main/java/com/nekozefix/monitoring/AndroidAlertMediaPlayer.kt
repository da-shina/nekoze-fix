package com.nekozefix.monitoring

import android.content.Context
import android.media.MediaPlayer

/**
 * Android の MediaPlayer を使った [AlertMediaPlayer] の実機実装。
 * ループ再生は MediaPlayer の looping を使い、停止時は pause + 先頭巻き戻しで
 * 再生準備を保持したまま即時停止する(再開始時に prepare 不要)。
 */
class AndroidAlertMediaPlayer(context: Context) : AlertMediaPlayer {

    private val appContext = context.applicationContext
    private var player: MediaPlayer? = null

    override fun startLooping(resId: Int) {
        val current = player ?: MediaPlayer.create(appContext, resId)?.also { created ->
            created.isLooping = true
            player = created
        } ?: return

        if (!current.isPlaying) {
            current.seekTo(0)
            current.start()
        }
    }

    override fun stop() {
        player?.let { current ->
            if (current.isPlaying) {
                current.pause()
            }
            current.seekTo(0)
        }
    }

    override fun isPlaying(): Boolean = player?.isPlaying == true

    override fun release() {
        player?.release()
        player = null
    }
}
