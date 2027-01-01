package com.nekozefix.session

import com.nekozefix.types.CameraPosition

/// 設定ストレージの抽象。SharedPreferences とテスト用実装を隠蔽する。
interface SettingsStorage {

    fun getFloat(key: String, defaultValue: Float): Float

    fun putFloat(key: String, value: Float)

    fun getBoolean(key: String, defaultValue: Boolean): Boolean

    fun putBoolean(key: String, value: Boolean)

    fun getString(key: String, defaultValue: String?): String?

    fun putString(key: String, value: String?)
}

/// SharedPreferences ベースの [SettingsStorage] 実装（本番用）。
class SharedPreferencesStorage(private val prefs: android.content.SharedPreferences) : SettingsStorage {

    override fun getFloat(key: String, defaultValue: Float): Float =
        prefs.getFloat(key, defaultValue)

    override fun putFloat(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        prefs.getBoolean(key, defaultValue)

    override fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    override fun getString(key: String, defaultValue: String?): String? =
        prefs.getString(key, defaultValue)

    override fun putString(key: String, value: String?) {
        prefs.edit().putString(key, value).apply()
    }
}

/// 設定永続化ストア。
/// 猫背閾値（1–20°、デフォルト5.0°）、前出し距離閾値（1–30%、デフォルト8.0%）、
/// 監視フラグ、カメラ位置を [SettingsStorage] に保存する。
class SettingsStore(private val storage: SettingsStorage) {

    companion object {
        private const val KEY_SLOUCH_THRESHOLD_DEGREES = "slouch_threshold_degrees"
        private const val KEY_SLOUCH_DISTANCE_THRESHOLD_PERCENT = "slouch_distance_threshold_percent"
        private const val KEY_IS_MONITORING_ENABLED = "is_monitoring_enabled"
        private const val KEY_CAMERA_POSITION = "camera_position"

        const val DEFAULT_SLOUCH_THRESHOLD_DEGREES = 5.0f
        const val DEFAULT_SLOUCH_DISTANCE_THRESHOLD_PERCENT = 8.0f
        const val DEFAULT_IS_MONITORING_ENABLED = false
        const val DEFAULT_CAMERA_POSITION = CameraPosition.FRONT

        val MIN_SLOUCH_THRESHOLD_DEGREES = 1.0f
        val MAX_SLOUCH_THRESHOLD_DEGREES = 20.0f
        val MIN_SLOUCH_DISTANCE_THRESHOLD_PERCENT = 1.0f
        val MAX_SLOUCH_DISTANCE_THRESHOLD_PERCENT = 30.0f
    }

    /** 猫背判定閾値（度）。範囲外値はクランプされる。 */
    var slouchThresholdDegrees: Float
        get() = storage.getFloat(KEY_SLOUCH_THRESHOLD_DEGREES, DEFAULT_SLOUCH_THRESHOLD_DEGREES)
        set(value) {
            val clamped = value.coerceIn(MIN_SLOUCH_THRESHOLD_DEGREES, MAX_SLOUCH_THRESHOLD_DEGREES)
            storage.putFloat(KEY_SLOUCH_THRESHOLD_DEGREES, clamped)
        }

    /** 前出し距離閾値（パーセント）。範囲外値はクランプされる。 */
    var slouchDistanceThresholdPercent: Float
        get() = storage.getFloat(KEY_SLOUCH_DISTANCE_THRESHOLD_PERCENT, DEFAULT_SLOUCH_DISTANCE_THRESHOLD_PERCENT)
        set(value) {
            val clamped = value.coerceIn(MIN_SLOUCH_DISTANCE_THRESHOLD_PERCENT, MAX_SLOUCH_DISTANCE_THRESHOLD_PERCENT)
            storage.putFloat(KEY_SLOUCH_DISTANCE_THRESHOLD_PERCENT, clamped)
        }

    /** 監視有効フラグ。 */
    var isMonitoringEnabled: Boolean
        get() = storage.getBoolean(KEY_IS_MONITORING_ENABLED, DEFAULT_IS_MONITORING_ENABLED)
        set(value) {
            storage.putBoolean(KEY_IS_MONITORING_ENABLED, value)
        }

    /** カメラ位置（CameraPosition.FRONT / CameraPosition.BACK）。 */
    var cameraPosition: CameraPosition
        get() {
            val stored = storage.getString(KEY_CAMERA_POSITION, DEFAULT_CAMERA_POSITION.value) ?: DEFAULT_CAMERA_POSITION.value
            return CameraPosition.values().firstOrNull { it.value == stored } ?: DEFAULT_CAMERA_POSITION
        }
        set(value) {
            storage.putString(KEY_CAMERA_POSITION, value.value)
        }
}
