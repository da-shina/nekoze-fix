# Requirements Analysis — Clarifying Questions

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.

## Q1. Android minSdk / targetSdk

The iOS app targets iOS 17. For Android, what minimum and target SDK versions should the port support?

A. minSdk 24 (Android 7.0 Nougat) / targetSdk 34 (Android 14)
B. minSdk 21 (Android 5.0 Lollipop) / targetSdk 34 (Android 14)
C. minSdk 26 (Android 8.0 Oreo) / targetSdk 34 (Android 14)
D. Not yet defined

X. Other (please specify)

[Answer]: C

## Q2. Camera library for the Android port

The iOS app uses AVFoundation for camera capture. Which Android camera API should the port use?

A. CameraX (modern, recommended, lifecycle-aware)
B. Camera2 (lower-level, more control)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q3. Pose detection library for the Android port

The iOS app uses Vision framework (VNDetectHumanBodyPoseRequest + face fallback). Which Android pose detection approach should the port use?

A. ML Kit Pose Detection (Google's on-device ML SDK)
B. Android Vision / CameraX MLKit integration
C. Not yet defined

X. Other (please specify)

[Answer]: B

## Q4. Calibration and slouch gate thresholds

The iOS app uses 5.0s stable calibration (median ±5°, dropout tolerance 1.0s) and 5.0s continuous slouch for alert fire. Should the Android port keep the same thresholds?

A. Yes — keep 5.0s calibration and 5.0s slouch gate unchanged
B. No — adjust thresholds (specify below)
C. Not yet defined

X. Other (please specify)

[Answer]: A (keep 5.0s calibration and 5.0s slouch gate unchanged, same as iOS)

## Q5. Alert sound format

The iOS app plays a repeating .caf alert sound via AVAudioSession `.playback` + `.duckOthers`. What audio format/approach should the Android port use for the alert?

A. MediaPlayer with a raw resource (MP3/WAV/OGG), looping playback
B. AudioManager sound pool
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q6. Test framework for Android port

Team practices affirm test-after with 80% line coverage floor + CI before merge. Which Android test framework should be used?

A. JUnit 4 + JUnit 5 for unit tests, Espresso for UI tests
B. JUnit 5 only, no UI tests for MVP
C. Not yet defined

X. Other (please specify)

[Answer]: B

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: C (minSdk 26 / targetSdk 34)
- Q2: A (CameraX)
- Q3: B (CameraX MLKit integration)
- Q4: A (keep 5.0s calibration and 5.0s slouch gate unchanged, same as iOS)
- Q5: A (MediaPlayer + raw resource, looping playback)
- Q6: B (JUnit 5 only, no UI tests for MVP)

[Answer]: Looks correct
