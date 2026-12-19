package com.nekozefix

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import android.content.Context
import com.nekozefix.camera.CameraPermissionManager
import com.nekozefix.camera.CameraPreview
import com.nekozefix.camera.FrameThrottle
import com.nekozefix.camera.PoseFrameRouter
import com.nekozefix.calibration.CalibrationLogic
import com.nekozefix.calibration.CalibrationView
import com.nekozefix.calibration.InMemoryBaselineProvider
import com.nekozefix.domain.PostureAnalyzer
import com.nekozefix.monitoring.AlertPlayer
import com.nekozefix.monitoring.AndroidAlertMediaPlayer
import com.nekozefix.monitoring.MonitorView
import com.nekozefix.services.DimPowerPolicy
import com.nekozefix.services.DeviceRotationService
import com.nekozefix.services.MotionService
import com.nekozefix.session.CalibrationListener
import com.nekozefix.session.CalibrationResult
import com.nekozefix.session.PostureSessionManager
import com.nekozefix.session.SettingsStore
import com.nekozefix.session.SharedPreferencesStorage
import com.nekozefix.types.CameraAuthorization
import com.nekozefix.types.MotionUpdateFrequency
import com.nekozefix.types.SkeletonGuide
import com.nekozefix.types.SessionPhase
import com.nekozefix.ui.PermissionContent
import com.nekozefix.ui.PermissionView
import com.nekozefix.ui.PostureOverlayView
import com.nekozefix.ui.RootView
import com.nekozefix.ui.SplashView
import com.nekozefix.ui.ViewId
import com.nekozefix.ui.theme.NekozeFixTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NekozeFixTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NekozeFixApp()
                }
            }
        }
    }
}

@Composable
private fun NekozeFixApp() {
    val context = LocalContext.current
    val activity = context as ComponentActivity

    // 純Kotlinの画面クラス群は Compose の State を持たないため、状態が変わる操作の直後に
    // tick を進めて再読込させることで画面を更新する。
    val tickState = remember { mutableIntStateOf(0) }
    var refreshTick by tickState

    val session = remember { PostureSessionManager() }
    val rootView = remember(session) { RootView(session) }
    val permissionManager = remember { CameraPermissionManager() }
    val baselineProvider = remember { InMemoryBaselineProvider() }

    var authorization by remember { mutableStateOf(CameraAuthorization.NOT_DETERMINED) }

    fun refreshAuthorizationFromSystem() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED

        val status = when {
            granted -> CameraAuthorization.GRANTED
            permissionManager.currentStatus == CameraAuthorization.GRANTED ->
                CameraAuthorization.DENIED

            else -> permissionManager.currentStatus
        }
        permissionManager.onAuthorizationChanged(status)
        authorization = status
        if (status == CameraAuthorization.GRANTED && session.phase == SessionPhase.Permission) {
            session.grantCameraPermission()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            permissionManager.onAuthorizationChanged(CameraAuthorization.GRANTED)
            authorization = CameraAuthorization.GRANTED
            session.grantCameraPermission()
        } else {
            permissionManager.onAuthorizationChanged(CameraAuthorization.DENIED)
            authorization = CameraAuthorization.DENIED
            session.denyCameraPermission()
        }
        refreshTick++
    }

    val splashView = remember(rootView) {
        SplashView().apply {
            onStart = {
                rootView.onLaunch()
                tickState.intValue++
            }
        }
    }

    val permissionView = remember {
        PermissionView().apply {
            onRequest = {
                permissionManager.requestPermission()
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    val calibrationListener = remember {
        object : CalibrationListener {
            override fun onCalibrationResult(result: CalibrationResult) {
                tickState.intValue++
            }
        }
    }

    val calibrationView = remember(session, calibrationListener) {
        CalibrationView(session, CalibrationLogic(), calibrationListener) {
            SystemClock.elapsedRealtime()
        }
    }

    val motionService = remember { MotionService() }
    val dimPowerPolicy = remember { DimPowerPolicy() }
    val frameThrottle = remember { FrameThrottle() }
    val settingsStore = remember {
        val prefs = context.getSharedPreferences("nekoze_fix_settings", Context.MODE_PRIVATE)
        SettingsStore(SharedPreferencesStorage(prefs))
    }
    val deviceRotationService = remember(context) {
        DeviceRotationService(context) { rotation ->
            motionService.applyFrequency(
                if (Math.abs(rotation.pitch) > 0.5f) MotionUpdateFrequency.HZ_30 else MotionUpdateFrequency.HZ_15
            )
        }
    }

    val monitorView = remember(session) {
        MonitorView(
            session,
            AlertPlayer(AndroidAlertMediaPlayer(context), R.raw.alert_sound),
            baselineProvider,
        )
    }

    val poseFrameRouter = remember(session, calibrationView, monitorView, baselineProvider, frameThrottle, dimPowerPolicy) {
        PoseFrameRouter(
            calibrationView = calibrationView,
            monitorView = monitorView,
            baselineProvider = baselineProvider,
            frameThrottle = frameThrottle,
            dimPowerPolicy = dimPowerPolicy,
            analyzer = PostureAnalyzer(),
            // 画面更新は間引き後のサンプル処理時にのみ通知する（フレーム毎ではない）
            onUpdate = { tickState.intValue++ },
        )
    }

    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    refreshAuthorizationFromSystem()
                    tickState.intValue++
                }

                Lifecycle.Event.ON_START -> {
                    rootView.onForeground()
                    tickState.intValue++
                }

                Lifecycle.Event.ON_STOP -> {
                    rootView.onBackground()
                    tickState.intValue++
                }

                else -> Unit
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    // 再読込トリガーとして tick を読んでから現在のフェーズを描画する。
    val tick = refreshTick
    val currentViewId = rootView.currentViewId()

    // 許可済みのまま権限画面に入った場合は校正フェーズへ自動で進む。
    LaunchedEffect(currentViewId, authorization) {
        if (currentViewId == ViewId.Permission && authorization == CameraAuthorization.GRANTED) {
            session.grantCameraPermission()
            refreshTick++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        when (currentViewId) {
            ViewId.Splash -> SplashScreen(splashView)
            ViewId.Permission -> PermissionScreen(
                view = permissionView,
                authorization = authorization,
            )

            ViewId.Calibration -> CalibrationScreen(
                view = calibrationView,
                authorization = authorization,
                refreshKey = refreshTick,
                onAction = { refreshTick++ },
                poseFrameRouter = poseFrameRouter,
            )

            ViewId.Monitoring -> MonitoringScreen(
                view = monitorView,
                refreshKey = refreshTick,
                onAction = { refreshTick++ },
            )
        }
    }
}

@Composable
private fun SplashScreen(view: SplashView) {
    Text(text = "NekozeFix", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "姿勢をチェックして、猫背をお知らせします。",
        style = MaterialTheme.typography.bodyLarge,
    )
    Spacer(modifier = Modifier.height(24.dp))
    Button(onClick = { view.onStartClicked() }) {
        Text(text = "開始")
    }
}

@Composable
private fun PermissionScreen(view: PermissionView, authorization: CameraAuthorization) {
    val content = view.contentFor(authorization)

    Text(text = "カメラ権限", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = when (content) {
            PermissionContent.Granted -> "カメラ権限が許可されています。"
            PermissionContent.Denied -> "カメラ権限が拒否されています。再試行できます。"
            PermissionContent.NotDetermined -> "カメラ権限はまだ確認されていません。"
        },
        style = MaterialTheme.typography.bodyLarge,
    )
    Spacer(modifier = Modifier.height(24.dp))
    Button(
        onClick = { view.onRequestClicked() },
        enabled = authorization != CameraAuthorization.GRANTED,
    ) {
        Text(
            text = if (authorization == CameraAuthorization.GRANTED) {
                "許可済み"
            } else {
                "カメラ権限をリクエスト"
            },
        )
    }
    if (authorization == CameraAuthorization.DENIED) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "設定アプリから権限を許可することもできます。" +
                "画面に戻ると状態が自動で更新されます。",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun CalibrationScreen(
    view: CalibrationView,
    authorization: CameraAuthorization,
    refreshKey: Int,
    onAction: () -> Unit,
    poseFrameRouter: PoseFrameRouter,
) {
    // CalibrationView の skeletonGuide 更新を Compose 状態として追跡し、
    // オーバーレイを再描画する（プレーン var プロパティだけでは再構成がトリガーされないため）。
    val skeletonGuideState = remember(view) { mutableStateOf(view.skeletonGuide) }
    DisposableEffect(view) {
        val previous = view.onSkeletonGuideChanged
        view.onSkeletonGuideChanged = { guide ->
            previous(guide)
            skeletonGuideState.value = guide
        }
        onDispose {
            view.onSkeletonGuideChanged = previous
        }
    }

    // CameraPreview は key の外に置く。key 内にあると refreshKey の変化
    // （フレーム毎の再読込）で PreviewView が破棄・再生成され、カメラ映像が明滅する。
    Text(text = "校正", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(8.dp))
    Box(
        modifier = Modifier.fillMaxWidth().height(300.dp),
    ) {
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onPoseFrame = { frame ->
                // フレーム毎に tick を進めない（画面更新は PoseFrameRouter.onUpdate
                // 経由の間引き済み通知で行う）
                poseFrameRouter.onPoseFrame(frame)
            },
        )
        PostureOverlayView(
            skeletonGuide = skeletonGuideState.value,
            modifier = Modifier.fillMaxSize(),
        )
    }
    key(refreshKey) {
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = view.progress?.let { progress ->
            "経過: ${progress.elapsedSeconds} 秒\nサンプル数: ${progress.samples}"
        } ?: "校正はまだ開始されていません",
        style = MaterialTheme.typography.bodyLarge,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "カメラ接続前はサンプルが供給されないため、校正は完了しません。",
        style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(modifier = Modifier.height(24.dp))
    Row {
        Button(
            onClick = {
                view.cameraAuthorization = authorization
                view.start(SystemClock.elapsedRealtime())
                onAction()
            },
            enabled = !view.isCalibrating,
        ) {
            Text(text = "開始")
        }
        Spacer(modifier = Modifier.padding(4.dp))
        Button(
            onClick = {
                view.pause(SystemClock.elapsedRealtime())
                onAction()
            },
            enabled = view.isCalibrating,
        ) {
            Text(text = "一時停止")
        }
        Spacer(modifier = Modifier.padding(4.dp))
        Button(
            onClick = {
                view.resume(SystemClock.elapsedRealtime())
                onAction()
            },
            enabled = !view.isCalibrating && view.progress != null,
        ) {
            Text(text = "再開")
        }
    }
    }
}

@Composable
private fun MonitoringScreen(view: MonitorView, refreshKey: Int, onAction: () -> Unit) {
    key(refreshKey) {
    Text(text = "監視", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "現在の評決: ${view.currentVerdict}\n" +
            "アラート: ${if (view.alertActive) "有効" else "無効"}\n" +
            "監視中: ${if (view.isMonitoring) "はい" else "いいえ"}\n" +
            "タイマー: ${view.timerSeconds} 秒\n" +
            "校正基線: ${if (view.currentBaseline != null) "あり" else "なし"}",
        style = MaterialTheme.typography.bodyLarge,
    )
    Spacer(modifier = Modifier.height(24.dp))
    Row {
        Button(
            onClick = {
                view.startMonitoring()
                onAction()
            },
            enabled = !view.isMonitoring,
        ) {
            Text(text = "監視開始")
        }
        Spacer(modifier = Modifier.padding(4.dp))
        Button(
            onClick = {
                view.stopMonitoring()
                onAction()
            },
            enabled = view.isMonitoring,
        ) {
            Text(text = "停止")
        }
        Spacer(modifier = Modifier.padding(4.dp))
        Button(
            onClick = {
                view.resetMonitoring()
                onAction()
            },
        ) {
            Text(text = "リセット")
        }
    }
    }
}
