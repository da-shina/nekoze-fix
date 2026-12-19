# Practices Discovery — Interview Questions

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.

## Q1. Way of Working — integration branch

The lead draft inferred trunk-based development with GitHub Flow: short-lived feature/fix branches merge into one integration branch. Draft says `main`.

Which branch does work merge into?

A. `main`
B. Another branch (name it below)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q2. Walking Skeleton — build a thin end-to-end slice first?

A walking skeleton is a minimal version that runs the whole way through, built first to prove the pieces connect before the real features go in.

Build a thin end-to-end slice (Types→Domain→Services→Session→UI) verified by the Construction Verification Command, then take a human checkpoint approval, before later units?

A. Yes — build the walking skeleton first
B. No — skip the skeleton ceremony
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q3. Testing Posture — methodology and ordering

Draft inferred `test-after`: implement each testable layer, then write and run that layer's tests. For mvp scope this adds an 80% line-coverage floor and CI execution before merge.

Does this testing posture work for you?

A. Yes — test-after, then write and run tests per layer, 80% coverage floor + CI before merge
B. No — different methodology or ordering (describe below)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q4. Deployment — staging and production

Draft inferred deploy-on-merge to a staging-equivalent (internal test/alpha track), with production (Play Store production track) gated on manual tech lead + product owner approval, plus smoke test and rollback.

Does this deployment approach work for you?

A. Yes — deploy-on-merge to staging, production gated on manual approval with smoke test + rollback
B. No — different deployment approach (describe below)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q5. Code Style — Kotlin idiom, ktlint/detekt

Draft inferred Kotlin idiom for the Android port (not a Swift port), ktlint/detekt, camelCase, no hardcoded secrets.

Does this code style work for you?

A. Yes — Kotlin idiom, ktlint/detekt, camelCase, no hardcoded secrets
B. No — different code style (describe below)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: A (integration branch: main)
- Q2: A (walking skeleton: build first)
- Q3: A (testing: test-after, 80% coverage + CI)
- Q4: A (deployment: deploy-on-merge to staging, production gated)
- Q5: A (code style: Kotlin idiom, ktlint/detekt)

[Answer]: Looks correct
