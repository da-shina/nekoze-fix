# Code Structure — NekozeFix

## Repository Nature

This is the iOS/iPadOS SwiftUI application repository for NekozeFix. It contains 23 Swift source files under `NekozeFix/`, 34 XCTest files plus 1 test double under `NekozeFixTests/`, and the Xcode project `NekozeFix.xcodeproj` (scheme `NekozeFix`).

Build and test commands are documented in `README.md:28-40`:

```bash
xcodebuild -project NekozeFix.xcodeproj -scheme NekozeFix \
  -destination 'platform=iOS,name=<device-name>' build

xcodebuild -project NekozeFix.xcodeproj -scheme NekozeFix \
  -destination 'platform=iOS Simulator,name=iPhone 17 Pro' test
```

Project documentation and records live under `.kiro/` (steering, specs), `docs/adr/` (26 ADRs), `CONTEXT.md` (domain glossary), `measurements/`, and `scripts/`. The AI-DLC workspace is under `aidlc/`; `validate_components.py` is a small validation utility.

## Directory Layout

```
nekoze-fix/
├── NekozeFix/                       # App source (23 Swift files)
│   ├── NekozeFixApp.swift           # @main entry point
│   ├── Types/PostureTypes.swift     # Shared value types/protocols/enums
│   ├── Domain/                      # PostureAnalyzer, CalibrationLogic, TimedConditionGate
│   ├── Services/                    # CameraSessionManager, PoseDetector, MotionService,
│   │                                #   DeviceRotationService, AlertPlayer
│   ├── Session/                     # PostureSessionManager, DimPowerPolicy, FrameThrottle,
│   │                                #   MainHopGate, ProlongedAbsenceTracker, SettingsStore
│   ├── UI/                          # RootView, SplashView, PermissionView, CalibrationView,
│   │                                #   MonitorView, CameraPreviewView, PostureOverlayView
│   ├── Assets.xcassets/             # App icons/images
│   ├── Resources/usagi-to-kame.caf  # Alert sound
│   └── Info.plist
├── NekozeFixTests/                  # XCTest suite (34 test files + 1 test double)
├── NekozeFix.xcodeproj/             # Xcode project (scheme NekozeFix)
├── README.md                        # Usage, build/test commands, audio credit
├── CONTEXT.md                       # Domain glossary
├── CLAUDE.md                        # Project memory pointer
├── LICENSE                          # MIT
├── .coderabbit.yaml
├── .kiro/
│   ├── steering/                    # product.md, tech.md, structure.md, roadmap.md, ...
│   └── specs/                       # Feature specs (requirements/design/tasks/research)
├── docs/adr/                        # ADR-0001 .. ADR-0026
├── measurements/raw/                # Device measurement logs
├── scripts/measure-dim.sh
├── aidlc/                           # AI-DLC workspace (codekb, memory, intents)
└── validate_components.py           # Component YAML well-formedness utility
```

## File Classification

| File/Directory | Type | Classification | Purpose |
|----------------|------|----------------|---------|
| `NekozeFix/**/*.swift` | Swift source | Application | App implementation across 5 layers |
| `NekozeFixTests/*.swift` | Swift tests | Test | XCTest suites and test doubles |
| `NekozeFix.xcodeproj/project.pbxproj` | Xcode project | Build config | Targets, schemes, file registration |
| `README.md` | Markdown | Documentation | Usage, build/test commands, credits |
| `CONTEXT.md` | Markdown | Documentation | Domain terminology |
| `.kiro/steering/*.md` | Markdown | Project memory | Product/tech/structure/roadmap guidance |
| `.kiro/specs/<feature>/*` | Markdown/JSON | Specification | Feature requirements, design, tasks, measurements |
| `docs/adr/*.md` | Markdown | Architecture record | Decision records 0001–0026 |
| `measurements/**`, `scripts/**` | Data/script | Measurement tooling | Raw logs and measurement helper |
| `aidlc/**` | Markdown/JSON | AI-DLC workspace | Knowledge base, memory, intents |
| `validate_components.py` | Python | Utility | Validates components YAML input |

## Code Patterns Observed (from source)

The app follows these Swift patterns:

- **Value objects & enums** in `Types/PostureTypes.swift` — 39 types total, 17 with business logic individually analyzed, 22 pure data types.
- **`@MainActor` state machine** — `PostureSessionManager` serializes all state transitions; `setPhase` is the sole write path.
- **Protocol seams** in Types — `VideoRotationConnection`, `DeviceRotationServiceProtocol`, `FaceFallbackGating` allow test fakes.
- **Two-queue camera architecture** — `sessionQueue` (control) and `detectionQueue` (Vision inference) separated; `alwaysDiscardsLateVideoFrames = true`.
- **3-stage reference vector resolution** — gravity → shoulderLine → imageVertical; gravity only applies (θ−90°) rotation.
- **Timed condition gate** — fires once after `requiredDuration` of continuous condition, resets immediately on false.
- **Settings via UserDefaults** — 4 persisted items with range validation and legacy-key migration.

## Code Quality Indicators

- 23 Swift source files in `NekozeFix/` across 5 layers; 34 XCTest files plus 1 test double in `NekozeFixTests/`.
- Swift doc comments reference `.kiro/specs/*/design.md`, `docs/adr/`, and `CONTEXT.md`.
- Build/test commands are documented in `README.md:28-40`; no lint or CI configuration is present.
- 8 feature specs under `.kiro/specs/` and 26 ADRs under `docs/adr/`.

## Left Out

No build outputs, dependency folders, or IDE caches are tracked. `.git/` is skipped. Measurement logs and reverse-engineering knowledge-base documents were read for context.
