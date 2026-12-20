package com.nekozefix.ui

import com.nekozefix.types.CameraAuthorization

/// カメラ権限リクエスト画面 (FR2, FR2.1–FR2.4, BR2.3–BR2.6)。
/// 権限ステータスに応じて「許可済み / 拒否済み / 未決定」の表示を切り替え、
/// 拒否・未決定時には再試行・設定ボタンを提示する。
class PermissionView {

    /** カメラ権限リクエストボタンのデータテストID。 */
    val requestButtonDataTestId = "btn-request-camera"
    /** 再試行ボタンのデータテストID。 */
    val retryButtonDataTestId = "btn-retry-camera"
    /** 設定画面を開くボタンのデータテストID。 */
    val settingsButtonDataTestId = "btn-open-settings"

    var onRequest: (() -> Unit)? = null
    var onRetry: (() -> Unit)? = null
    var onSettings: (() -> Unit)? = null

    fun onRequestClicked() {
        onRequest?.invoke()
    }

    fun onRetryClicked() {
        onRetry?.invoke()
    }

    fun onSettingsClicked() {
        onSettings?.invoke()
    }

    /** 現在の権限ステータスに応じた表示コンテンツを返す (BR2.3–BR2.6)。 */
    fun contentFor(status: CameraAuthorization): PermissionContent {
        return when (status) {
            CameraAuthorization.GRANTED -> PermissionContent.Granted
            CameraAuthorization.DENIED -> PermissionContent.Denied
            CameraAuthorization.NOT_DETERMINED -> PermissionContent.NotDetermined
        }
    }
}

/// 権限画面の表示コンテンツ。
sealed class PermissionContent {
    object Granted : PermissionContent()
    object Denied : PermissionContent()
    object NotDetermined : PermissionContent()
}
