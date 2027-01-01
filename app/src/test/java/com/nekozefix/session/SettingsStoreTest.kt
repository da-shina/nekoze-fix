package com.nekozefix.session

import com.nekozefix.types.CameraPosition
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** SettingsStorage のテスト用インメモリ実装。 */
class InMemorySettingsStorage : SettingsStorage {

    private val values = mutableMapOf<String, Any?>()

    override fun getFloat(key: String, defaultValue: Float): Float =
        values[key] as? Float ?: defaultValue

    override fun putFloat(key: String, value: Float) {
        values[key] = value
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        values[key] as? Boolean ?: defaultValue

    override fun putBoolean(key: String, value: Boolean) {
        values[key] = value
    }

    override fun getString(key: String, defaultValue: String?): String? =
        values[key] as? String ?: defaultValue

    override fun putString(key: String, value: String?) {
        if (value == null) {
            values.remove(key)
        } else {
            values[key] = value
        }
    }
}

class SettingsStoreTest {

    private fun newStore() = SettingsStore(InMemorySettingsStorage())

    @Test
    fun defaultValuesAreReturned() {
        val store = newStore()

        assertEquals(5.0f, store.slouchThresholdDegrees)
        assertEquals(8.0f, store.slouchDistanceThresholdPercent)
        assertEquals(false, store.isMonitoringEnabled)
        assertEquals(CameraPosition.FRONT, store.cameraPosition)
    }

    @Test
    fun slouchThresholdIsClampedToValidRange() {
        val store = newStore()

        store.slouchThresholdDegrees = 0.0f
        assertEquals(1.0f, store.slouchThresholdDegrees)

        store.slouchThresholdDegrees = 100.0f
        assertEquals(20.0f, store.slouchThresholdDegrees)

        store.slouchThresholdDegrees = 7.5f
        assertEquals(7.5f, store.slouchThresholdDegrees)
    }

    @Test
    fun distanceThresholdIsClampedToValidRange() {
        val store = newStore()

        store.slouchDistanceThresholdPercent = 0.0f
        assertEquals(1.0f, store.slouchDistanceThresholdPercent)

        store.slouchDistanceThresholdPercent = 100.0f
        assertEquals(30.0f, store.slouchDistanceThresholdPercent)
    }

    @Test
    fun monitoringFlagAndCameraPositionArePersisted() {
        val store = newStore()

        store.isMonitoringEnabled = true
        assertEquals(true, store.isMonitoringEnabled)

        store.cameraPosition = CameraPosition.BACK
        assertEquals(CameraPosition.BACK, store.cameraPosition)
    }
}
