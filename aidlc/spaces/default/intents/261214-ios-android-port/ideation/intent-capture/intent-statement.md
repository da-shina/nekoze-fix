# Intent Statement — nekozefix iOS → Android Port

## Problem Statement

Existing iOS nekozefix users cannot use equivalent features on Android. This initiative ports the iOS nekozefix posture-detection app to Android as a Minimum Viable Product, so that current iOS users have an Android version covering core flows in scope for version 1.0. [Q1][Q2][Q3]

## Target Customer

External customers — current iOS nekozefix users who want an Android version of the app. [Q2]

## Success Metrics

Pass/fail criteria for version 1.0 [Q3]:
- **AC-S1**: App launches and reaches the posture-monitoring screen on a physical Android device. [Q3][Q8]
- **AC-S2**: Camera permission can be granted or denied, and denied state shows a retry/settings path. [Q3][Q8]
- **AC-S3**: Calibration completes after a stable posture held for 5.0 seconds (median ±5° stability, dropout tolerance 1.0s), then transitions to monitoring phase. [Q3][Q8]
- **AC-S4**: In monitoring phase, slouch detected continuously for 5.0 seconds fires an alert; alert stops immediately when posture improves. [Q3][Q8]
- **AC-S5**: App moves to background and returns to foreground, resuming monitoring when calibration is complete and monitoring flag is true. [Q3][Q8]

Out of scope for version 1.0: threshold-adjustment sliders, dim-power mode, front/back camera switching, settings persistence, metrics logging, landscape orientation. [Q8]

## Initiative Trigger

Market pressure — users requested an Android version. [Q4]

## Initial Scope Signal

Workflow-selected scope: mvp. Product boundary for version 1.0: in scope — app launch, camera permission, 5.0s calibration, posture monitoring, slouch detection alert, background/foreground resume. Out of scope — threshold-adjustment sliders, dim-power mode, front/back camera switching, settings persistence, metrics logging, landscape orientation. [Q8]

## Assumptions & Open Questions

None.
