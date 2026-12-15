# Coursework Planner

[![Verify](https://github.com/itzkjha/coursework-planner/actions/workflows/verify.yml/badge.svg)](https://github.com/itzkjha/coursework-planner/actions/workflows/verify.yml)

**Offline Android · Java · Room · Lifecycle-aware UI**

A local coursework organizer by Krishna Jha for tracking courses, assignments and deadlines without an account or server. A dashboard summarizes total, upcoming, overdue and completed work.

## Supported workflow

Create/edit courses; add assignments with a due date and Low/Medium/High priority; edit or delete assignments and change completion status. Upcoming includes incomplete work due today or later; overdue means incomplete work before today. Referenced courses cannot be deleted until their assignments are moved or removed.

![Dashboard with synthetic coursework](assets/planner-dashboard.png)

## Build and run

Use Temurin JDK 25 for the Gradle daemon, Android SDK package `platforms;android-37.0`, Build Tools 36.0.0 and platform tools. Gradle 9.5.0 and AGP 9.3.3 are pinned; application source/target compatibility is Java 11.

```sh
./gradlew --no-daemon assembleDebug testDebugUnitTest lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
./gradlew --no-daemon connectedDebugAndroidTest
```

[Complete setup, SDK identifiers and emulator instructions](docs/setup.md). Use a disposable emulator for tests. The declared minimum is API 26; the verified runtime is API 37 ARM64.

## Architecture

Activities/fragments use ViewModels, a repository, Room DAO interfaces and SQLite. Reads are observable; writes use a single-thread executor and return pending/success/error results. Validation checks required fields, lengths, relationships, priority and date range before confirming persistence.

[Layer, entity and sequence diagrams](docs/architecture.md). `app/src/main/` holds the application, `app/src/test/` unit tests, `app/src/androidTest/` device tests, and `app/schemas/` the exported Room schema.

## Recorded verification

After original launcher branding: **build passed; 10 unit tests and 48 instrumentation tests passed; lint reported 0 errors and 36 warnings**. A regression verifies completed writes clear pending IDs even without a screen observer. It does not establish durable delivery of every concurrent notification.

[Exact results and historical checks](docs/verification.md) · [Hosted CI](docs/ci.md) · [Dependencies](docs/dependencies.md)

## Decisions and limits

Dates use epoch days rather than midnight timestamps. Foreign keys restrict parent deletion. Completion updates are separate from editor snapshots. Data persists locally between sessions; cloud sync, authentication and encrypted storage are not implemented.

API 26 execution, actual process-death recovery, cross-process retry deduplication and device backup/restore remain unverified. See [limitations](docs/limitations.md). Screenshots and the linked recording are genuine captures using synthetic data. The launcher uses original calendar/checkmark branding.

Author of original contributions: [Krishna Jha](https://github.com/itzkjha). [Third-party notices](THIRD_PARTY_NOTICES.md) · [License status](docs/license-status.md). Original contributions are [MIT licensed](LICENSE); third-party terms remain separate.

## Demonstration assets

[Rendered diagrams in light and dark themes](docs/diagrams.md). [Genuine workflow recording](assets/planner-demo.mp4) · [Editor](assets/planner-editor.png) · [Completed work](assets/planner-completed.png). The recording uses a preseeded fictional course, creates an assignment through the UI, completes it and shows the resulting dashboard.

[![Genuine recording frame showing the saved assignment in the Upcoming filter](assets/planner-demo-preview.png)](assets/planner-demo.mp4)

The recording shows saving and redisplaying the assignment; persistence across an application restart is established by tests, not this recording. The [large-font capture](assets/planner-large-font-dashboard.png) is historical evidence from earlier verification.

<p>
<img src="assets/planner-assignments.png" width="220" alt="Genuine assignment list with fictional coursework and mixed priorities">
<img src="assets/planner-editor.png" width="220" alt="Genuine assignment editor with selected due date and High priority">
<img src="assets/planner-completed.png" width="220" alt="Genuine Completed filter after marking the new assignment complete">
</p>

GitHub presents the MP4 as a file page rather than an inline player. [Download or open the MP4](https://github.com/itzkjha/coursework-planner/raw/refs/heads/main/assets/planner-demo.mp4); the genuine preview above links to its file page.
