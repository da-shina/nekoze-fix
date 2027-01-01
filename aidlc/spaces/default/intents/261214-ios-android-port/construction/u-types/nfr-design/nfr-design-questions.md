# NFR Design — Clarifying Questions (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer. Walking-skeleton foundation.
- [nfr-requirements] NFR7 applied: SEC1.1 (no hardcoded secrets), SEC1.2 (no runtime secrets storage). Tech stack: Kotlin, Android Gradle Plugin, no external dependencies. Package com.nekozefix.types.
- [functional-design] u-types defines shared type contract; no UI, no user-facing workflows, no external API. 4-phase session state machine, calibration state machine, pose verdict emission, camera authorization lifecycle. BR1.1–BR1.12 validation/constraint/authorization rules.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types; in-process synchronous; no external boundaries.

## Q&A Summary

None yet — this is the first question set for u-types NFR Design.

## Q1. Security design for u-types

u-types has no runtime execution, no authentication, no authorization boundaries, no data protection needs beyond NFR7 (no hardcoded secrets). What security design applies?

A. None — u-types is a compile-time type contract with no security boundary; NFR7 (SEC1.1/SEC1.2) covers the only applicable security concern
B. Defense in depth with input validation, encryption, audit logging — defense-in-depth pattern applied to type definitions
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q2. Logical component design for u-types

u-types is a single library component (PostureTypes) with zero dependencies and no failure domains. What logical component design applies?

A. Single logical component: PostureTypes — universal type contract, leaf layer, no failure domain, no blast radius
B. Multiple logical components: split types by domain concern (session types, camera types, pose types, motion types)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q3. Performance/scalability/reliability/observability design for u-types

u-types has no runtime execution — no caching, no scaling, no health checks, no metrics, no tracing. What design applies to these NFR categories?

A. None — u-types has no runtime behavior; no performance, scalability, reliability, or observability design needed
B. Minimal design: add health check endpoint, structured logging, metrics for type loading
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: A (None — u-types is a compile-time type contract with no security boundary)
- Q2: A (Single logical component: PostureTypes — universal type contract, leaf layer, no failure domain)
- Q3: A (None — u-types has no runtime behavior; no performance/scalability/reliability/observability design needed)

- Looks correct
- Request changes

[Answer]: Looks correct
