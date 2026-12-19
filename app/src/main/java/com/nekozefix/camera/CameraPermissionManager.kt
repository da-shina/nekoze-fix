package com.nekozefix.camera

import com.nekozefix.types.CameraAuthorization

/// カメラ権限リクエストのライフサイクルを管理 (FR2.1, BR2.3)。
/// Android / CameraX の権限状態を受け取り、PermissionFlow 状態へマッピングする。
/// 実際の権限ダイアログ表示は CameraX / Android システムが担当し、
/// 本クラスは結果の受け取りと状態遷移のみを行う。
class CameraPermissionManager {

    /** カメラ権限リクエストライフサイクルの状態。 */
    enum class PermissionFlowState {
        REQUESTED, GRANTED, DENIED, NOT_DETERMINED, RETRY, SETTINGS, WAITING
    }

    /** 現在の権限フロー状態。 */
    data class PermissionFlow(
        val state: PermissionFlowState,
        val retryCount: Int = 0,
        val lastRequestedAt: Long? = null
    )

    private var status: CameraAuthorization = CameraAuthorization.NOT_DETERMINED
    private var retryCount: Int = 0
    private var lastRequestedAt: Long? = null

    /** 現在の CameraAuthorization ステータス。 */
    val currentStatus: CameraAuthorization get() = status

    /** 現在の PermissionFlow。 */
    val currentFlow: PermissionFlow
        get() = PermissionFlow(toFlowState(status), retryCount, lastRequestedAt)

    /** カメラ権限リクエストを発行 (state → REQUESTED) (BR2.3)。 */
    fun requestPermission() {
        retryCount++
        lastRequestedAt = System.currentTimeMillis()
        // 権限ダイアログの表示は CameraX / Android システムに委ねる。
        // 結果は onAuthorizationChanged で通知される。
    }

    /** Android / CameraX からの権限コールバックを受け取り、状態を更新 (BR2.3–BR2.6)。 */
    fun onAuthorizationChanged(status: CameraAuthorization) {
        this.status = status
    }

    private fun toFlowState(status: CameraAuthorization): PermissionFlowState {
        return when (status) {
            CameraAuthorization.GRANTED -> PermissionFlowState.GRANTED
            CameraAuthorization.DENIED -> PermissionFlowState.DENIED
            CameraAuthorization.NOT_DETERMINED -> PermissionFlowState.NOT_DETERMINED
        }
    }
}
