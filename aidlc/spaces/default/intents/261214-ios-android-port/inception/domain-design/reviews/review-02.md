**Reviewer:** aidlc-architecture-reviewer-agent

### Review

**Verdict:** READY
**Reviewer:** aidlc-architecture-reviewer-agent
**Date:** 2026-12-14T06:11:15Z
**Iteration:** 2
**Verdict Dictated:** no

### Findings

| ID | Severity | Location | Finding | Required action | Status |
|---|---|---|---|---|---|
| R-01 | Critical | aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/components.md > TimedConditionGate dependents | TimedConditionGate lists `SessionSnapshot` as a dependent, but `SessionSnapshot` is not a declared component — it is an entity owned by PostureTypes. This violates the well-formedness rule that every `component:`/`owned_by` named anywhere must be a declared component. | Remove `SessionSnapshot` from TimedConditionGate's dependents, or declare SessionSnapshot as a component if it is intended to be one. | Resolved (reviewer) |
| R-02 | Critical | aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/components.md > PostureSessionManager / PostureOverlayView depends_on/dependents symmetry | PostureSessionManager lists `PostureOverlayView` in its `dependents`, but `PostureOverlayView` does not list `PostureSessionManager` in its `depends_on` (PostureOverlayView's depends_on only lists PostureTypes). This violates the symmetric dependency rule. | Either add PostureSessionManager to PostureOverlayView's depends_on, or remove PostureOverlayView from PostureSessionManager's dependents. | Resolved (reviewer) |
| R-03 | Critical | aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/components.md > NekozeFixApp / RootView depends_on/dependents symmetry | NekozeFixApp lists `RootView` in its `dependents`, but `RootView` does not list `NekozeFixApp` in its `depends_on` (RootView's depends_on lists PostureTypes, PostureSessionManager, SettingsStore). This violates the symmetric dependency rule. | Either add NekozeFixApp to RootView's depends_on, or remove RootView from NekozeFixApp's dependents. | Resolved (reviewer) |
| R-04 | Critical | aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/components.md > CalibrationView / SettingsStore depends_on/dependents symmetry | CalibrationView lists `SettingsStore` in its `depends_on`, but `SettingsStore` does not list `CalibrationView` in its `dependents`. SettingsStore's dependents are: PostureSessionManager, NekozeFixApp, RootView. | Add CalibrationView to SettingsStore's dependents, or remove SettingsStore from CalibrationView's depends_on. | Resolved (reviewer) |
| R-05 | Critical | aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/components.md > MonitorView / SettingsStore depends_on/dependents symmetry | MonitorView lists `SettingsStore` in its `depends_on`, but `SettingsStore` does not list `MonitorView` in its `dependents`. | Add MonitorView to SettingsStore's dependents, or remove SettingsStore from MonitorView's depends_on. | Resolved (reviewer) |
| R-06 | Critical | aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/components.md > PostureSessionManager depends_on (dependency direction) | PostureSessionManager (Session layer) lists `depends_on` for DimPowerPolicy, FrameThrottle, MainHopGate, ProlongedAbsenceTracker, and SettingsStore — all Session-layer components. The stage definition requires one-way dependency direction UI → Session → Services → Domain → Types where each layer calls only the layer directly below it. Session calling Session violates this. | Re-model intra-Session coordination so PostureSessionManager does not declare Session-layer components as depends_on, or document the deliberate exception in the Rationale/ADR. | Resolved (reviewer) |
| R-07 | Major | aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/components.md vs requirements.md > Out of Scope contradiction | requirements.md marks "Dim-power mode (deferred to post-MVP)" and "Settings persistence (deferred to post-MVP)" as out of scope for MVP, yet components.md includes DimPowerPolicy and SettingsStore as components with PostureSessionManager depending on them. This is a contradiction between requirements scope and the component catalogue. | Either remove DimPowerPolicy and SettingsStore from the MVP component catalogue (and remove PostureSessionManager's depends_on on them), or update requirements.md to remove them from Out of Scope. | Resolved (reviewer) |
| R-08 | Minor | aidlc/spaces/default/intents/261214-ios-android-port/inception/domain-design/decisions.md > ADR-005 Context | ADR-005 references "Q4 confirmed keeping 5.0s calibration", but the Q&A file (domain-design-questions.md) only contains Q1–Q3. Q4 does not appear as a question in the Q&A file, making this cross-reference unresolvable. | Either add Q4 to the Q&A file with its answer, or change ADR-005 to reference the requirements.md source ([Q4]) instead of the Q&A. | Resolved (reviewer) |

> R-01 Reviewer note: SessionSnapshot removed from TimedConditionGate's dependents; SessionSnapshot remains a declared entity owned by PostureTypes

> R-02 Reviewer note: PostureSessionManager dependents lists PostureOverlayView; PostureOverlayView depends_on lists PostureSessionManager — symmetric

> R-03 Reviewer note: NekozeFixApp dependents lists RootView; RootView depends_on lists NekozeFixApp — symmetric

> R-04 Reviewer note: SettingsStore removed from catalogue; CalibrationView depends_on references only PostureTypes and PostureSessionManager

> R-05 Reviewer note: SettingsStore removed from catalogue; MonitorView depends_on references only PostureTypes and PostureSessionManager

> R-06 Reviewer note: PostureSessionManager depends_on contains only Types/Domain/Services components; FrameThrottle, MainHopGate, ProlongedAbsenceTracker removed, each with empty dependents and PostureTypes-only depends_on

> R-07 Reviewer note: DimPowerPolicy and SettingsStore absent from the component catalogue; ADR-008 documents the exclusion

> R-08 Reviewer note: ADR-005 Context references requirements.md [Q4]
