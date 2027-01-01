package com.nekozefix.camera

/**
 * Vision 推論の間引き判定器 (SPEC-mod-services-02, SPEC-mod-services-03 関連)。
 * 上限 FPS と暗転時 FPS でフレームを間引きし、推論負荷を軽減する。
 * 表示専用で判定ロジックを持たない。
 */
class FrameThrottle(
    /** 通常時の上限 FPS（暫定 15.0）。 */
    private val maxFps: Float = 15.0f,
    /** 暗転時の上限 FPS（暫定 10.0）。 */
    private val dimmedFps: Float = 10.0f,
) {

    /** 現在暗転中か。 */
    var isDimmed: Boolean = false
        private set

    /** 前回推論時刻（ミリ秒）。 */
    private var lastInferenceTimeMs: Long = -1

    /** 暗転状態を更新する。 */
    fun setDimmed(dimmed: Boolean) {
        isDimmed = dimmed
    }

    /**
     * 推論を実行すべきか判定する。
     * 上限 FPS を超えるフレームは間引きする。
     */
    fun shouldInfer(nowMs: Long): Boolean {
        if (lastInferenceTimeMs < 0) {
            lastInferenceTimeMs = nowMs
            return true
        }
        val intervalMs = if (isDimmed) {
            (1000.0 / dimmedFps).toLong()
        } else {
            (1000.0 / maxFps).toLong()
        }
        if (nowMs - lastInferenceTimeMs >= intervalMs) {
            lastInferenceTimeMs = nowMs
            return true
        }
        return false
    }

    /** 現在の間引き間隔（ミリ秒）を返す。 */
    fun currentIntervalMs(): Long {
        return if (isDimmed) {
            (1000.0 / dimmedFps).toLong()
        } else {
            (1000.0 / maxFps).toLong()
        }
    }
}
