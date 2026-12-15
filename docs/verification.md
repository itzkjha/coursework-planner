# Current verification

Original launcher branding was rebuilt and tested on the disposable API37 ARM64 emulator. Final suite: 10 unit tests and 48 instrumentation tests, zero failures/errors/skips. The extra public method checks launcher resource resolution/drawing and the manifest reference. Lint: 36 warnings, zero errors. Five initial IconLauncherShape warnings were corrected by rounding the normal fallback assets; final lint and full instrumentation were rerun. The original UI workflow fixture passed separately (one private method), and is not included in the public 48.

The new launcher was actually inspected. Eight fresh synthetic app screenshots were captured; seven are included in this candidate. The 38.4-second silent recording shows an existing fictional course, assignment creation, completion, filters and final counts. Only the short launcher tail was trimmed using passthrough export; original footage remains private. The minimum-API/process-death/backup limitations remain.

All 13 technical diagrams across the portfolio were rendered and inspected in light/dark variants with Mermaid CLI 12.2.0 and a local headless browser. Hosted CI subsequently passed; GitHub-native Mermaid rendering remains a separate rendering check.

## Earlier recorded baseline


Fresh local execution on December 15, 2026 with Temurin 25.0.5.1+2, Gradle 9.5.0, AGP 9.3.3 and a disposable API 37 ARM64 emulator:

- Debug APK build, Java compilation, resources and manifest processing passed.
- 10 unit tests passed; zero failures, errors or skips.
- 47 instrumentation tests passed; zero failures, errors or skips. Private screenshot fixtures are absent from this repository.
- Android lint: 36 warnings, 0 errors. Warnings remain visible.

A new regression first failed because completed writes remained marked pending without an event observer. The model now observes each in-flight operation independently of screen observers and removes observers at completion or model cleanup. The regression covers two writes with no event observer and passed in the full rerun. All previous date-validation and UI assertions were retained.

Earlier verification separately passed five 200% font checks and captured the genuine synthetic screenshots. Those checks and captures were not repeated during assembly. The assets predate the operation-tracking fix, whose behavior does not alter their depicted UI.

Run the README commands on a disposable emulator. The 47 tests here comprise the 46 prior functional tests plus the new lifecycle regression. A prior 47-test total included a private screenshot fixture instead. See limitations.md for minimum-API, process-death, notification and backup boundaries. Hosted build/unit/lint subsequently passed; instrumentation remains local only. See [hosted CI](ci.md).

## Reproduction boundaries

Commands match the included scripts and configuration. The results above describe recorded executions, not a new test run whenever this document changes. A fresh manual setup on a second computer remains unverified; hosted CI subsequently passed. Mermaid definitions were checked against implementation relationships; local light/dark rendering has been inspected; GitHub-native rendering remains unverified.

## Hosted publication verification

[Verify run](https://github.com/itzkjha/coursework-planner/actions/runs/49537982050) passed for `2d3f294c40486af559bb6f450c9a8fbcacf7965c`. Android debug build, unit-test task and lint passed. The Gradle build completed in 1m 50s. Hosted logs do not print individual unit-test or lint-warning totals; the last local counts remain 10 unit tests and 36 lint warnings. The 48 API 37 ARM64 instrumentation tests are local results and are not configured in hosted CI.
