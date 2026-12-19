package com.nekozefix.services

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.nekozefix.types.DeviceRotation

/// デバイス回転角取得サービス (SPEC-mod-services-07, SPEC-mod-services-10)。
/// 加速度センサーからデバイスの傾き（回転角）を取得し、リスナーに通知する。
/// 実際のカメラプレビュー層との再接続（recreate）は呼び出し側で制御する。
/// アセット非依存、ネットワーク非依存（端末内処理のみ）。
class DeviceRotationService(
    private val context: Context,
    private val onRotationChanged: (DeviceRotation) -> Unit,
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var isListening = false

    /** 回転角取得を開始する。 */
    fun start() {
        if (isListening || accelerometer == null) return
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
        isListening = true
    }

    /** 回転角取得を停止する。 */
    fun stop() {
        if (!isListening) return
        sensorManager.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        // 加速度ベクトルからデバイスの傾き（ピッチ・ロール）を概算
        val pitch = Math.atan2(y.toDouble(), Math.sqrt(x.toDouble() * x.toDouble() + z.toDouble() * z.toDouble())).toFloat()
        val roll = Math.atan2(-x.toDouble(), z.toDouble()).toFloat()
        onRotationChanged(DeviceRotation(pitch = pitch, roll = roll, timestamp = event.timestamp))
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // 精度変更は無視
    }
}
