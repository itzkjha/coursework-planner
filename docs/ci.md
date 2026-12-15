# Continuous integration

[Workflow source](../.github/workflows/verify.yml) · [Verified hosted run](https://github.com/itzkjha/coursework-planner/actions/runs/49537982050)

The initial hosted Verify run passed on December 15, 2026 for commit `2d3f294c40486af559bb6f450c9a8fbcacf7965c`. Android debug build, unit-test task and lint passed. The Gradle build completed in 1m 50s. Hosted logs do not print individual unit-test or lint-warning totals; the last local counts remain 10 unit tests and 36 lint warnings. The 48 API 37 ARM64 instrumentation tests are local results and are not configured in hosted CI.

## Configured job

`./gradlew --no-daemon assembleDebug testDebugUnitTest lintDebug` after installation of the exact declared SDK packages.

The workflow uses ubuntu-24.04, a 20-minute timeout, contents: read, push/pull_request/workflow_dispatch triggers and checkout with persist-credentials: false. It does not deploy or distribute release binaries and needs no repository secrets. Documentation updates can produce later runs; use the live Actions page for current status.

## Immutable action references

- actions/checkout v7.0.1: `3d3c42e5aac5ba805825da76410c181273ba90b1` ([official release](https://github.com/actions/checkout/releases/tag/v7.0.1)).
- actions/setup-java v6.3.0: `d1374f8ac74474200d16ef8ecee22c7ae7a51880` ([official release](https://github.com/actions/setup-java/releases/tag/v6.3.0)).


The immutable references were verified against the official action repositories before publication. The actual hosted run established runner and tool compatibility for this execution; self-hosted runners require their own review.
