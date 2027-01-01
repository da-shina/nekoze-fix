# Domain Design — NekozeFix iOS → Android Port (MVP)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app: 5-layer one-way dependency UI → Session → Services → Domain → Types; PostureSessionManager central coordinator; PostureTypes (39 types) universal contract.
- [component-inventory] 23 Swift components across 5 layers; dependency direction UI → Session → Services → Domain → Types; domain does not reference Services (gravity passed by value).
- [team-practices] Trunk-based GitHub Flow, test-after, 80% line coverage floor, Kotlin idiom, on-device-only processing.
- [requirements] FR1–FR6, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; CameraX + ML Kit; MediaPlayer alert; JUnit 5 only.

## Q&A Summary

- Q1: A — keep 5-layer Types → Domain → Services → Session → UI one-way dependency (mapped to Kotlin packages).
- Q2: A — one Session component (PostureSessionManager equivalent) owns phase state and coordinates all layers.
- Q3: A — one Types component owns all value objects/enums/protocols; no other layer owns types.

## Part A — Machine-Readable Component Catalogue

```yaml
components:
  - name: PostureTypes
    summary: Universal contract of value objects, enums, and protocols shared by all layers
    behaviour: >
      Owns all type definitions (SessionPhase, Keypoint, PoseFrame, PostureVerdict,
      ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition,
      CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency,
      etc.). No dependencies on any other component; every other layer depends on it.
      Gravity and reference-vector data are passed by value — Domain never touches Services.
    responsibilities:
      - Define shared value objects and enums used across all layers
      - Provide the common domain language for posture detection
    depends_on: []
    dependents:
      - component: PostureAnalyzer
        interaction: consumes posture types for analysis results
        style: sync
      - component: CalibrationLogic
        interaction: consumes calibration progress types
        style: sync
      - component: TimedConditionGate
        interaction: consumes gate condition types
        style: sync
      - component: CameraSessionManager
        interaction: consumes camera and authorization types
        style: sync
      - component: PoseDetector
        interaction: consumes pose and keypoint types
        style: sync
      - component: MotionService
        interaction: consumes motion and frequency types
        style: sync
      - component: DeviceRotationService
        interaction: consumes rotation types
        style: sync
      - component: AlertPlayer
        interaction: consumes alert types
        style: sync
      - component: PostureSessionManager
        interaction: consumes all types for session orchestration
        style: sync
      - component: FrameThrottle
        interaction: consumes throttle frequency types
        style: sync
      - component: MainHopGate
        interaction: consumes gate condition types
        style: sync
      - component: ProlongedAbsenceTracker
        interaction: consumes absence-tracking types
        style: sync
      - component: NekozeFixApp
        interaction: injects types into app entry
        style: sync
      - component: RootView
        interaction: consumes phase and view types
        style: sync
      - component: SplashView
        interaction: consumes splash-view types
        style: sync
      - component: PermissionView
        interaction: consumes permission-view types
        style: sync
      - component: CalibrationView
        interaction: consumes calibration-view types
        style: sync
      - component: MonitorView
        interaction: consumes monitor-view types
        style: sync
      - component: CameraPreviewView
        interaction: consumes camera-preview types
        style: sync
      - component: PostureOverlayView
        interaction: consumes overlay drawing types
        style: sync
    external_dependencies: []
    entities:
      - name: SessionPhase
        identifier: phase
        attributes: [splash, permission, calibration, monitoring]
        references: []
      - name: Keypoint
        identifier: id
        attributes: [x, y, confidence]
        references: []
      - name: PoseFrame
        identifier: timestamp
        attributes: [keypoints, presence]
        references: []
      - name: PostureVerdict
        identifier: id
        attributes: [good, slouch, not-detected]
        references: []
      - name: ReferenceVector
        identifier: id
        attributes: [gravity, shoulderLine, imageVertical]
        references: []
      - name: CalibrationProgress
        identifier: id
        attributes: [elapsedSeconds, samples]
        references: []
      - name: SessionSnapshot
        identifier: id
        attributes: [phase, verdict, timestamp]
        references: []
      - name: CameraPosition
        identifier: id
        attributes: [front, back]
        references: []
      - name: CameraAuthorization
        identifier: status
        attributes: [granted, denied, not-determined]
        references: []
      - name: DetectionPresence
        identifier: id
        attributes: [detected, not-detected]
        references: []
      - name: DisplayedPosture
        identifier: id
        attributes: [good, slouch]
        references: []
      - name: MotionUpdateFrequency
        identifier: id
        attributes: [30Hz, 15Hz, 10Hz]
        references: []
  - name: PostureAnalyzer
    summary: Near-side selection, angle judgment, and forward-protrusion distance judgment for posture
    behaviour: >
      Receives pose frames and reference vectors, selects the near side (left/right),
      computes shoulder-ear angle and forward-protrusion distance, and produces a
      PostureVerdict (good / slouch / not-detected). Pure domain logic — no Services
      references; gravity and vector data passed by value.
    responsibilities:
      - Near-side keypoint selection
      - Shoulder-ear angle computation
      - Forward-protrusion distance computation
      - Posture verdict emission
    depends_on:
      - component: PostureTypes
        interaction: consumes pose/verdict/vector types
        style: sync
    dependents:
      - component: PostureSessionManager
        interaction: receives posture verdicts for session state
        style: sync
    external_dependencies: []
    entities: []
  - name: CalibrationLogic
    summary: 5.0-second stable posture accumulation with median ±5° stability and 1.0s dropout tolerance
    behaviour: >
      Accumulates stable posture samples over 5.0 seconds, checks median ±5° stability
      with 1.0s dropout tolerance, and on completion applies the baseline posture and
      transitions to the monitoring phase. Pure domain logic.
    responsibilities:
      - Stable sample accumulation over 5.0 seconds
      - Median ±5° stability check
      - 1.0s dropout tolerance handling
      - Baseline posture application on completion
    depends_on:
      - component: PostureTypes
        interaction: consumes calibration progress types
        style: sync
    dependents:
      - component: PostureSessionManager
        interaction: receives calibration completion events
        style: sync
    external_dependencies: []
    entities: []
  - name: TimedConditionGate
    summary: requiredDuration continuous-condition gate that fires once and resets on false
    behaviour: >
      Generic timed condition gate used by both calibration (5.0s stable accumulation)
      and slouch detection (5.0s continuous slouch). Fires once when the condition holds
      for the required duration, and resets when the condition becomes false.
    responsibilities:
      - Track continuous condition duration
      - Fire once when requiredDuration is met
      - Reset on condition false
    depends_on:
      - component: PostureTypes
        interaction: consumes gate condition types
        style: sync
    dependents:
      - component: PostureSessionManager
        interaction: receives gate fired/cleared events
        style: sync
    external_dependencies: []
    entities: []
  - name: CameraSessionManager
    summary: CameraX lifecycle, camera permission, and sample-buffer delivery
    behaviour: >
      Manages CameraX camera lifecycle, requests camera permission on launch, delivers
      camera sample buffers to the detection pipeline, and handles granted/denied/
      not-determined permission states with retry/settings paths.
    responsibilities:
      - CameraX lifecycle management
      - Camera permission request and state handling
      - Sample buffer delegate delivery
      - Permission denied → retry/settings path
    depends_on:
      - component: PostureTypes
        interaction: consumes camera and authorization types
        style: sync
    dependents:
      - component: PostureSessionManager
        interaction: receives camera frames and permission state
        style: sync
    external_dependencies:
      - name: CameraX
        kind: third-party-api
        purpose: Camera capture and lifecycle-aware management
      - name: Android Framework
        kind: other
        purpose: Camera permissions and surface texture
    entities: []
  - name: PoseDetector
    summary: ML Kit Pose Detection via CameraX MLKit integration with face fallback
    behaviour: >
      Runs ML Kit Pose Detection on camera frames via CameraX MLKit integration,
      with a two-pass body pose plus face fallback strategy. Produces PoseFrame and
      keypoint data for domain analysis.
    responsibilities:
      - ML Kit Pose Detection execution
      - Two-pass body pose + face fallback
      - PoseFrame emission to analysis pipeline
    depends_on:
      - component: PostureTypes
        interaction: consumes pose and keypoint types
        style: sync
    dependents:
      - component: PostureSessionManager
        interaction: receives pose detection results
        style: sync
    external_dependencies:
      - name: ML Kit
        kind: third-party-api
        purpose: On-device pose detection
    entities: []
  - name: MotionService
    summary: Gravity sensor readings via background serial queue at 30/15/10 Hz
    behaviour: >
      Provides device gravity readings via a background serial queue, with a 0.5s hold
      rule and selectable update frequencies (30/15/10 Hz). Gravity data is passed by
      value to the domain layer for reference-vector resolution.
    responsibilities:
      - Gravity sensor reading via background serial queue
      - 0.5s hold rule for stability
      - Selectable update frequencies (30/15/10 Hz)
    depends_on:
      - component: PostureTypes
        interaction: consumes motion and frequency types
        style: sync
    dependents:
      - component: PostureSessionManager
        interaction: receives gravity updates for reference-vector resolution
        style: sync
    external_dependencies:
      - name: Android Sensor Framework
        kind: other
        purpose: Gravity sensor access
    entities: []
  - name: DeviceRotationService
    summary: Preview/capture rotation angles exposed via published rotation state
    behaviour: >
      Tracks device rotation using preview and capture angles, exposing rotation state
      as published values on the main thread. Used by the camera preview layer to adjust
      preview orientation.
    responsibilities:
      - Device rotation tracking
      - Preview/capture angle publishing
      - Main-thread rotation state exposure
    depends_on:
      - component: PostureTypes
        interaction: consumes rotation types
        style: sync
    dependents:
      - component: PostureSessionManager
        interaction: receives rotation state for session coordination
        style: sync
    external_dependencies:
      - name: Android Display/Rotation APIs
        kind: other
        purpose: Device rotation angle access
    entities: []
  - name: AlertPlayer
    summary: Repeating alert sound playback via MediaPlayer with raw resource
    behaviour: >
      Plays a repeating alert sound via MediaPlayer using a raw resource (MP3/WAV/OGG).
      Starts on slouch gate fire, stops immediately on posture improvement, and loops
      continuously while active.
    responsibilities:
      - MediaPlayer looping playback
      - Raw resource (MP3/WAV/OGG) loading
      - Start/stop loop on slouch gate events
    depends_on:
      - component: PostureTypes
        interaction: consumes alert types
        style: sync
    dependents:
      - component: PostureSessionManager
        interaction: receives slouch gate fire/clear commands
        style: sync
    external_dependencies:
      - name: MediaPlayer
        kind: other
        purpose: Audio playback via Android media framework
    entities: []
  - name: PostureSessionManager
    summary: Central 5-phase session state machine coordinating all layers
    behaviour: >
      The central coordinator (single-threaded orchestration) owning the 5-phase session
      state machine (splash → permission → calibration → monitoring). Sets phase via the
      sole write path, and coordinates camera, pose detection, domain analysis, slouch
      gating, alert playback, dimming power policy, and UI updates.
      Intra-Session coordination with FrameThrottle, MainHopGate, and ProlongedAbsenceTracker
      is expressed through the shared session state and MainHopGate serialization,
      not through Session-layer component dependencies.
    responsibilities:
      - 5-phase session state machine ownership
      - Sole phase write path (setPhase)
      - Coordination of camera, pose, domain, alert, and UI layers
      - Background/foreground resume handling with monitoring flag
    depends_on:
      - component: PostureTypes
        interaction: consumes all types for orchestration
        style: sync
      - component: PostureAnalyzer
        interaction: sends pose frames, receives posture verdicts
        style: sync
      - component: CalibrationLogic
        interaction: drives calibration accumulation, receives completion
        style: sync
      - component: TimedConditionGate
        interaction: configures gate duration, receives fired/cleared events
        style: sync
      - component: CameraSessionManager
        interaction: starts/stops camera, receives frames and permission state
        style: sync
      - component: PoseDetector
        interaction: triggers detection, receives pose results
        style: sync
      - component: MotionService
        interaction: requests gravity updates for reference-vector resolution
        style: sync
      - component: DeviceRotationService
        interaction: reads rotation state for preview orientation
        style: sync
      - component: AlertPlayer
        interaction: starts/stops alert loop on slouch events
        style: sync
    dependents:
      - component: NekozeFixApp
        interaction: owns and injects session manager into RootView
        style: sync
      - component: RootView
        interaction: receives phase state for view switching
        style: sync
      - component: SplashView
        interaction: receives idle-phase state
        style: sync
      - component: PermissionView
        interaction: receives permission state and bootstrap trigger
        style: sync
      - component: CalibrationView
        interaction: receives calibration phase state
        style: sync
      - component: MonitorView
        interaction: receives monitoring phase state and verdicts
        style: sync
      - component: CameraPreviewView
        interaction: provides camera preview integration
        style: sync
      - component: PostureOverlayView
        interaction: provides session snapshot for overlay drawing
        style: sync
    external_dependencies: []
    entities: []
  - name: FrameThrottle
    summary: Vision inference throttling (15fps normal, 10fps dimmed)
    behaviour: >
      Throttles Vision/ML Kit inference frequency: 15fps during normal operation and
      10fps during dimmed power state, reducing CPU load while maintaining responsiveness.
      Coordinated by PostureSessionManager through shared session state.
    responsibilities:
      - Inference frequency throttling (15fps normal / 10fps dimmed)
      - Frame drop decision for detection pipeline
    depends_on:
      - component: PostureTypes
        interaction: consumes throttle frequency types
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
  - name: MainHopGate
    summary: Pre-main-thread 3-condition gate with lock-protected hand-off
    behaviour: >
      Enforces a 3-condition gate before main-thread hand-off, protected by a lock to
      serialize state updates and prevent deadlock or duplicate hand-off slots. Ensures
      all session state mutations happen on the main thread.
      Used by PostureSessionManager for main-thread serialization.
    responsibilities:
      - 3-condition pre-main-thread gate enforcement
      - Lock-protected serialized state updates
      - Deadlock and duplicate hand-off prevention
    depends_on:
      - component: PostureTypes
        interaction: consumes gate condition types
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
  - name: ProlongedAbsenceTracker
    summary: Long-absence tracking (60s) with face-fallback throttle at 5s
    behaviour: >
      Tracks prolonged user absence (60s threshold) to trigger dimmed power state, and
      applies a 5s throttle to face-fallback detection during absence to reduce load.
      Reports absence events to PostureSessionManager through shared session state.
    responsibilities:
      - Long-absence tracking with 60s threshold
      - Face-fallback detection throttling at 5s
      - Absence event emission to power policy
    depends_on:
      - component: PostureTypes
        interaction: consumes absence-tracking types
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
  - name: NekozeFixApp
    summary: Application entry point owning PostureSessionManager
    behaviour: >
      The Android Application entry point. Owns PostureSessionManager as an
      application-scoped dependency and injects it into RootView. Holds app-level
      lifecycle and configuration.
    responsibilities:
      - Application entry point (@Application / @main equivalent)
      - Owns PostureSessionManager
      - Dependency injection into RootView
    depends_on:
      - component: PostureTypes
        interaction: consumes app-level types
        style: sync
      - component: PostureSessionManager
        interaction: owns and injects session manager
        style: sync
    dependents:
      - component: RootView
        interaction: receives injected dependencies for view tree
        style: sync
    external_dependencies:
      - name: Android Application Framework
        kind: other
        purpose: Application lifecycle and context
    entities: []
  - name: RootView
    summary: Phase-based view switching and background/foreground handling
    behaviour: >
      The root composable/view that switches between SplashView, PermissionView,
      CalibrationView, and MonitorView based on session phase. Handles onResume/onPause
      for background/foreground: pauses camera and audio on background, resumes monitoring
      on foreground when calibration is complete and monitoring flag is true.
    responsibilities:
      - Phase-based view switching (Splash/Permission/Calibration/Monitor)
      - Background/foreground lifecycle handling
      - Camera/audio pause on background, monitoring resume on foreground
    depends_on:
      - component: PostureTypes
        interaction: consumes phase and view types
        style: sync
      - component: PostureSessionManager
        interaction: receives phase state for view switching
        style: sync
      - component: NekozeFixApp
        interaction: receives app entry point for lifecycle and injection
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
  - name: SplashView
    summary: Idle-phase screen with Start calibration button
    behaviour: >
      The idle-phase screen shown before calibration starts. Displays a Start calibration
      button that transitions to the calibration phase.
    responsibilities:
      - Idle-phase screen rendering
      - Start calibration button handling
    depends_on:
      - component: PostureTypes
        interaction: consumes splash-view types
        style: sync
      - component: PostureSessionManager
        interaction: receives idle-phase state
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
  - name: PermissionView
    summary: Camera permission request, denied content, and retry/settings path
    behaviour: >
      Requests camera access on launch. Granted state proceeds to calibration; denied
      state shows retry/settings path; not-determined state waits and retries. Calls
      bootstrap() to initialize the session.
    responsibilities:
      - Camera permission request on launch
      - Denied-state retry/settings content
      - Not-determined wait-and-retry
      - Bootstrap() invocation
    depends_on:
      - component: PostureTypes
        interaction: consumes permission-view types
        style: sync
      - component: PostureSessionManager
        interaction: receives permission state and bootstrap trigger
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
  - name: CalibrationView
    summary: Camera preview, overlay, timer, and tap pause/resume for calibration
    behaviour: >
      The calibration screen: camera preview with posture overlay, 5.0s timer, tap to
      pause/resume calibration. On appear, calls startCalibration() to begin accumulation.
    responsibilities:
      - Camera preview and posture overlay rendering
      - 5.0s calibration timer display
      - Tap pause/resume handling
      - startCalibration() invocation on appear
    depends_on:
      - component: PostureTypes
        interaction: consumes calibration-view types
        style: sync
      - component: PostureSessionManager
        interaction: receives calibration phase state
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
  - name: MonitorView
    summary: Monitoring display with posture indicator, threshold sliders, and control buttons
    behaviour: >
      The monitoring screen: posture indicator (good / slouch / person not detected),
      threshold sliders (angle/distance), control buttons, and dim overlay. Displays the
      current posture verdict and alert state.
    responsibilities:
      - Posture indicator display (good/slouch/not-detected)
      - Threshold sliders (angle/distance)
      - Control buttons and dim overlay
      - Posture verdict rendering
    depends_on:
      - component: PostureTypes
        interaction: consumes monitor-view types
        style: sync
      - component: PostureSessionManager
        interaction: receives monitoring phase state and verdicts
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
  - name: CameraPreviewView
    summary: CameraX preview layer wrapper with rotation subscription
    behaviour: >
      Wraps the CameraX preview surface as an Android view, subscribes to preview rotation
      angles, and handles surface lifecycle. Provides the camera preview for calibration
      and monitoring screens.
    responsibilities:
      - CameraX preview surface wrapping
      - Preview rotation angle subscription
      - Surface lifecycle handling
    depends_on:
      - component: PostureTypes
        interaction: consumes camera-preview types
        style: sync
      - component: PostureSessionManager
        interaction: receives preview integration from session manager
        style: sync
    dependents: []
    external_dependencies:
      - name: CameraX Preview
        kind: third-party-api
        purpose: Camera preview surface
    entities: []
  - name: PostureOverlayView
    summary: Shoulder/ear/near-side lines, reference line, and angle/distance guide drawing
    behaviour: >
      Draws shoulder/ear/near-side lines, reference line, and angle/distance guides over
      the camera preview. Reads the current SessionSnapshot for posture data and renders
      visual feedback in aspect-fit mode with normalizePoint mapping.
    depends_on:
      - component: PostureTypes
        interaction: consumes overlay drawing types and SessionSnapshot entity
        style: sync
      - component: PostureSessionManager
        interaction: receives session state for overlay context
        style: sync
    dependents: []
    external_dependencies: []
    entities: []
```

## Part B — Human-Readable View

### Component Diagram

```mermaid
flowchart BT
    TYPES[PostureTypes<br/>Types layer — 39 value objects/enums]
    ANA[PostureAnalyzer<br/>Domain — near-side + angle + distance]
    CAL[CalibrationLogic<br/>Domain — 5.0s stable accumulation]
    GATE[TimedConditionGate<br/>Domain — requiredDuration gate]
    CAM[CameraSessionManager<br/>Services — CameraX lifecycle + permission]
    POSE[PoseDetector<br/>Services — ML Kit + face fallback]
    MOT[MotionService<br/>Services — gravity 30/15/10 Hz]
    ROT[DeviceRotationService<br/>Services — rotation angles]
    ALERT[AlertPlayer<br/>Services — MediaPlayer looping]
    SESS[PostureSessionManager<br/>Session — 5-phase state machine]
    THR[FrameThrottle<br/>Session — 15/10 fps inference]
    GATE2[MainHopGate<br/>Session — 3-condition main-thread gate]
    ABSENT[ProlongedAbsenceTracker<br/>Session — 60s absence]
    APP[NekozeFixApp<br/>UI — app entry point]
    ROOT[RootView<br/>UI — phase-based view switching]
    SPLASH[SplashView<br/>UI — idle screen]
    PERM[PermissionView<br/>UI — camera permission]
    CALIB[CalibrationView<br/>UI — calibration screen]
    MON[MonitorView<br/>UI — monitoring screen]
    PREV[CameraPreviewView<br/>UI — CameraX preview]
    OVER[PostureOverlayView<br/>UI — overlay drawing]

    APP --> ROOT
    ROOT --> SPLASH
    ROOT --> PERM
    ROOT --> CALIB
    ROOT --> MON
    SESS --> TYPES
    SESS --> ANA
    SESS --> CAL
    SESS --> GATE
    SESS --> CAM
    SESS --> POSE
    SESS --> MOT
    SESS --> ROT
    SESS --> ALERT
    ANA --> TYPES
    CAL --> TYPES
    GATE --> TYPES
    CAM --> TYPES
    POSE --> TYPES
    MOT --> TYPES
    ROT --> TYPES
    ALERT --> TYPES
    THR --> TYPES
    GATE2 --> TYPES
    ABSENT --> TYPES
    APP --> TYPES
    ROOT --> TYPES
    SPLASH --> TYPES
    SPLASH --> SESS
    PERM --> TYPES
    PERM --> SESS
    CALIB --> TYPES
    CALIB --> SESS
    MON --> TYPES
    MON --> SESS
    PREV --> TYPES
    PREV --> SESS
    OVER --> TYPES
    OVER --> SESS
```

**Text fallback:** Dependency direction is UI → Session → Services → Domain → Types. Each layer calls only the layer directly below it. Domain (PostureAnalyzer, CalibrationLogic, TimedConditionGate) depends only on PostureTypes. Services depend only on PostureTypes. Session (PostureSessionManager) depends on Services, Domain, and Types — intra-Session coordination (FrameThrottle, MainHopGate, ProlongedAbsenceTracker) is via shared session state and MainHopGate serialization, not Session-layer component dependencies. UI depends on Session and Types.

### Component Summary

| Component | Purpose | Depends On | Dependents | Entities Owned |
|-----------|---------|------------|------------|----------------|
| PostureTypes | Universal type contract (39 types) | None | All 20 other components | 13 entities |
| PostureAnalyzer | Near-side angle + distance judgment | PostureTypes | PostureSessionManager | — |
| CalibrationLogic | 5.0s stable accumulation | PostureTypes | PostureSessionManager | — |
| TimedConditionGate | requiredDuration continuous gate | PostureTypes | PostureSessionManager | — |
| CameraSessionManager | CameraX lifecycle + permission | PostureTypes | PostureSessionManager | — |
| PoseDetector | ML Kit pose + face fallback | PostureTypes | PostureSessionManager | — |
| MotionService | Gravity 30/15/10 Hz | PostureTypes | PostureSessionManager | — |
| DeviceRotationService | Rotation angles | PostureTypes | PostureSessionManager | — |
| AlertPlayer | MediaPlayer looping alert | PostureTypes | PostureSessionManager | — |
| PostureSessionManager | 5-phase session state machine | Lower layers only | All UI components | — |
| FrameThrottle | 15/10 fps inference throttle | PostureTypes | — | — |
| MainHopGate | 3-condition main-thread gate | PostureTypes | — | — |
| ProlongedAbsenceTracker | 60s absence tracking | PostureTypes | — | — |
| NekozeFixApp | App entry point | PostureTypes, PostureSessionManager | RootView | — |
| RootView | Phase-based view switching | PostureTypes, PostureSessionManager, NekozeFixApp | — | — |
| SplashView | Idle screen | PostureTypes, PostureSessionManager | — | — |
| PermissionView | Camera permission | PostureTypes, PostureSessionManager | — | — |
| CalibrationView | Calibration screen | PostureTypes, PostureSessionManager | — | — |
| MonitorView | Monitoring screen | PostureTypes, PostureSessionManager | — | — |
| CameraPreviewView | CameraX preview wrapper | PostureTypes, PostureSessionManager | — | — |
| PostureOverlayView | Overlay line drawing | PostureTypes, PostureSessionManager | — | — |

### Entity Ownership

| Entity | Owning Component | Identifier | Attributes | References |
|--------|-----------------|------------|------------|------------|
| SessionPhase | PostureTypes | phase | splash, permission, calibration, monitoring | — |
| Keypoint | PostureTypes | id | x, y, confidence | — |
| PoseFrame | PostureTypes | timestamp | keypoints, presence | — |
| PostureVerdict | PostureTypes | id | good, slouch, not-detected | — |
| ReferenceVector | PostureTypes | id | gravity, shoulderLine, imageVertical | — |
| CalibrationProgress | PostureTypes | id | elapsedSeconds, samples | — |
| SessionSnapshot | PostureTypes | id | phase, verdict, timestamp | — |
| CameraPosition | PostureTypes | id | front, back | — |
| CameraAuthorization | PostureTypes | status | granted, denied, not-determined | — |
| DetectionPresence | PostureTypes | id | detected, not-detected | — |
| DisplayedPosture | PostureTypes | id | good, slouch | — |
| MotionUpdateFrequency | PostureTypes | id | 30Hz, 15Hz, 10Hz | — |

### External Dependencies

| Component | Dependency | Kind | Purpose |
|-----------|------------|------|---------|
| CameraSessionManager | CameraX | third-party-api | Camera capture and lifecycle-aware management |
| CameraSessionManager | Android Framework | other | Camera permissions and surface texture |
| PoseDetector | ML Kit | third-party-api | On-device pose detection |
| MotionService | Android Sensor Framework | other | Gravity sensor access |
| DeviceRotationService | Android Display/Rotation APIs | other | Device rotation angle access |
| AlertPlayer | MediaPlayer | other | Audio playback via Android media framework |
| NekozeFixApp | Android Application Framework | other | Application lifecycle and context |
| CameraPreviewView | CameraX Preview | third-party-api | Camera preview surface |

### Rationale

| Component | Reason for Separate Building Block |
|-----------|-----------------------------------|
| PostureTypes | Universal contract with no dependencies; every layer depends on it. Distinct concern (type definitions) with the slowest change rate. |
| PostureAnalyzer | Pure posture-judgment logic; distinct from capture (Services) and orchestration (Session). |
| CalibrationLogic | Distinct 5.0s accumulation business rule; independently testable timing logic. |
| TimedConditionGate | Reusable generic gate used by both calibration and slouch detection; distinct cross-cutting timing concern. |
| CameraSessionManager | CameraX lifecycle and permission handling; distinct infrastructure concern from pose detection. |
| PoseDetector | ML Kit integration; distinct ML inference concern from camera lifecycle. |
| MotionService | Gravity sensor access; distinct sensor concern from camera and pose. |
| DeviceRotationService | Rotation angle tracking; distinct from camera preview and motion. |
| AlertPlayer | MediaPlayer audio playback; distinct media concern from all analysis. |
| PostureSessionManager | Central 5-phase state machine; natural integration point but kept as one component per Q2 decision. Intra-Session coordination uses shared session state, not Session-layer component dependencies. |
| FrameThrottle | Inference throttling; distinct performance concern. Coordinated via shared session state. |
| MainHopGate | Main-thread serialization; distinct concurrency-safety concern. Used by PostureSessionManager via shared state. |
| ProlongedAbsenceTracker | Long-absence tracking; distinct from frame throttle and main-hop gate. Reports to PostureSessionManager via shared state. |
| NekozeFixApp | App entry point; distinct lifecycle/di concern from views. |
| RootView | Phase-based view switching; distinct UI orchestration concern. |
| SplashView / PermissionView / CalibrationView / MonitorView | Distinct per-phase UI concerns with separate lifecycles and interactions. |
| CameraPreviewView | CameraX preview surface; distinct view concern from overlay drawing. |
| PostureOverlayView | Overlay line drawing; distinct rendering concern from preview. |

**Alternatives Rejected:** None — the 5-layer one-way decomposition matches the iOS architecture (Q1: A) and was the only viable decomposition given the one-way dependency constraint and the session-manager/session-types single-ownership decisions (Q2: A, Q3: A). DimPowerPolicy and SettingsStore were excluded from MVP per requirements.md Out of Scope.

## Part C — Notes

- The domain layer remains pure: PostureAnalyzer, CalibrationLogic, and TimedConditionGate depend only on PostureTypes (gravity/vector passed by value), never on Services.
- DimPowerPolicy and SettingsStore are excluded from the MVP component catalogue because requirements.md marks "Dim-power mode" and "Settings persistence" as Out of Scope for MVP. If added post-MVP, they would be reintroduced as Session-layer components.
- All remaining 21 iOS components map to Android components with identical responsibilities, adapted to Kotlin/Android APIs (CameraX, ML Kit, MediaPlayer, SharedPreferences, Sensor Framework).
- Deployment topology and tech stack details are deferred to Units Generation and later stages, per the Domain Design stage scope.
