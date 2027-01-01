package com.nekozefix.monitoring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** AlertMediaPlayer のテスト用 fake。呼び出し回数と再生状態を記録する。 */
class FakeAlertMediaPlayer : AlertMediaPlayer {

    var startLoopingCalls: Int = 0
        private set

    var lastResId: Int? = null
        private set

    var stopCalls: Int = 0
        private set

    var released: Boolean = false
        private set

    private var playing: Boolean = false

    override fun startLooping(resId: Int) {
        startLoopingCalls++
        lastResId = resId
        playing = true
    }

    override fun stop() {
        stopCalls++
        playing = false
    }

    override fun isPlaying(): Boolean = playing

    override fun release() {
        released = true
        playing = false
    }
}

class AlertPlayerTest {

    private val mediaPlayer = FakeAlertMediaPlayer()
    private val player = AlertPlayer(mediaPlayer, ALERT_RES_ID)

    @Test
    fun initiallyInactive() {
        assertFalse(player.isAlertActive())
        assertFalse(mediaPlayer.isPlaying())
    }

    @Test
    fun startAlertLoopStartsLoopingPlaybackAndMarksActive() {
        player.startAlertLoop()

        assertEquals(ALERT_RES_ID, mediaPlayer.lastResId)
        assertEquals(1, mediaPlayer.startLoopingCalls)
        assertTrue(mediaPlayer.isPlaying())
        assertTrue(player.isAlertActive())
    }

    @Test
    fun startAlertLoopWhenAlreadyActiveDoesNotRestart() {
        player.startAlertLoop()
        player.startAlertLoop()

        assertEquals(1, mediaPlayer.startLoopingCalls)
        assertTrue(player.isAlertActive())
    }

    @Test
    fun stopAlertLoopStopsPlaybackAndClearsActive() {
        player.startAlertLoop()
        player.stopAlertLoop()

        assertEquals(1, mediaPlayer.stopCalls)
        assertFalse(mediaPlayer.isPlaying())
        assertFalse(player.isAlertActive())
    }

    @Test
    fun stopAlertLoopWhenNotActiveIsNoOp() {
        player.stopAlertLoop()

        assertEquals(0, mediaPlayer.stopCalls)
        assertFalse(player.isAlertActive())
    }

    @Test
    fun canRestartAfterStop() {
        player.startAlertLoop()
        player.stopAlertLoop()
        player.startAlertLoop()

        assertEquals(2, mediaPlayer.startLoopingCalls)
        assertTrue(mediaPlayer.isPlaying())
        assertTrue(player.isAlertActive())
    }

    private companion object {
        const val ALERT_RES_ID = 0x7f050001
    }
}
