package com.nekozefix.session

/// セッションエラー（C-05）。
/// CameraUnavailable / SessionNotInitialized の 2 バリアント。
/// 再試行なし、ログ出力のみ、クラッシュ伝搬なし。
sealed class SessionError(message: String) : Exception(message) {

    /// カメラが利用できない。
    object CameraUnavailable : SessionError("Camera is not available")

    /// セッションが初期化されていない。
    object SessionNotInitialized : SessionError("Session has not been initialized")
}
