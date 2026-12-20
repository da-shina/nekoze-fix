package com.nekozefix.monitoring

/// アラート音声再生の抽象。
/// プロダクションでは Android MediaPlayer をラップし、JUnit 5 テストでは fake を差し込む。
interface AlertMediaPlayer {

    /// 指定リソースをループ再生する。
    fun startLooping(resId: Int)

    /// 再生を停止する。
    fun stop()

    /// 再生中か。
    fun isPlaying(): Boolean

    /// リソースを解放する。
    fun release()
}
