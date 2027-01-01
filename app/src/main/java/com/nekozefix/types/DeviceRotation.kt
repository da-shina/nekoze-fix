package com.nekozefix.types

/// デバイス回転角（ピッチ・ロール）
data class DeviceRotation(
    /** ピッチ（前後傾き、ラジアン） */
    val pitch: Float,
    /** ロール（左右傾き、ラジアン） */
    val roll: Float,
    /** タイムスタンプ（ナノ秒） */
    val timestamp: Long,
)
