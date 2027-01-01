package com.nekozefix.camera

import com.nekozefix.types.CameraAuthorization
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class CameraPermissionManagerTest {

    @Test
    fun `initial state is NOT_DETERMINED with zero retry count`() {
        val manager = CameraPermissionManager()
        assertEquals(CameraAuthorization.NOT_DETERMINED, manager.currentStatus)
        assertEquals(0, manager.currentFlow.retryCount)
        assertNull(manager.currentFlow.lastRequestedAt)
    }

    @Test
    fun `requestPermission increments retry count and sets REQUESTED flow`() {
        val manager = CameraPermissionManager()
        manager.requestPermission()
        assertEquals(1, manager.currentFlow.retryCount)
        assertNotNull(manager.currentFlow.lastRequestedAt)
        assertEquals(CameraPermissionManager.PermissionFlowState.NOT_DETERMINED, manager.currentFlow.state)
    }

    @Test
    fun `onAuthorizationChanged GRANTED updates status and flow`() {
        val manager = CameraPermissionManager()
        manager.onAuthorizationChanged(CameraAuthorization.GRANTED)
        assertEquals(CameraAuthorization.GRANTED, manager.currentStatus)
        assertEquals(CameraPermissionManager.PermissionFlowState.GRANTED, manager.currentFlow.state)
    }

    @Test
    fun `onAuthorizationChanged DENIED updates status and flow`() {
        val manager = CameraPermissionManager()
        manager.onAuthorizationChanged(CameraAuthorization.DENIED)
        assertEquals(CameraAuthorization.DENIED, manager.currentStatus)
        assertEquals(CameraPermissionManager.PermissionFlowState.DENIED, manager.currentFlow.state)
    }

    @Test
    fun `onAuthorizationChanged NOT_DETERMINED updates status and flow`() {
        val manager = CameraPermissionManager()
        manager.onAuthorizationChanged(CameraAuthorization.NOT_DETERMINED)
        assertEquals(CameraAuthorization.NOT_DETERMINED, manager.currentStatus)
        assertEquals(CameraPermissionManager.PermissionFlowState.NOT_DETERMINED, manager.currentFlow.state)
    }

    @Test
    fun `multiple requestPermission calls accumulate retry count`() {
        val manager = CameraPermissionManager()
        manager.requestPermission()
        manager.requestPermission()
        manager.requestPermission()
        assertEquals(3, manager.currentFlow.retryCount)
    }
}
