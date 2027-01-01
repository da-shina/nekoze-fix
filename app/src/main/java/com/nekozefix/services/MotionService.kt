package com.nekozefix.services

import com.nekozefix.types.MotionUpdateFrequency

/// 重力取得サービス。
/// 30Hz / 15Hz / 10Hz の3頻度で重力値を取得し、公開値（latestGravityInKeypointSpace）として保持する。
/// ドメイン層へは値渡しで渡す（Services への参照を持たせない）。
class MotionService {

    /** 現在の重力取得頻度。既定は 30Hz。 */
    var frequency: MotionUpdateFrequency = MotionUpdateFrequency.HZ_30
        private set

    /** キーポイント空間に変換済みの最新重力。判定は読取り時の最新公開値を使用する。 */
    var latestGravityInKeypointSpace: FloatArray = floatArrayOf(0.0f, 0.0f, -1.0f)
        private set

    /** 重力取得を開始する。 */
    fun start() {
        // 実機では Android SensorManager (TYPE_GRAVITY) で重力取得を開始する。
        // 本スケルトンでは頻度設定のみを保持し、重力値は外部から供給される。
    }

    /** 重力取得を停止する。 */
    fun stop() {
        // 実機では Android SensorManager のリスナー登録を解除する。
    }

    /** 重力取得頻度を変更する。動作中は即時反映、停止中は次回開始から反映する。 */
    fun applyFrequency(newFrequency: MotionUpdateFrequency) {
        frequency = newFrequency
    }

    /**
     * 新しい重力測定値を受理し、公開値を更新する。
     * 実質同一の受信時は公開値の更新を抑制する（NFR: 不要な再描画を防ぐ）。
     */
    fun updateGravity(gravity: FloatArray) {
        if (gravity.size != 3) return
        if (gravityContentEquals(latestGravityInKeypointSpace, gravity)) return
        latestGravityInKeypointSpace = gravity.copyOf()
    }

    private fun gravityContentEquals(a: FloatArray, b: FloatArray): Boolean {
        if (a.size != b.size) return false
        for (i in a.indices) {
            if (a[i] != b[i]) return false
        }
        return true
    }
}
