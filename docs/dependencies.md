# Build and dependency notes

Toolchain: Gradle 9.5.0, Android Gradle Plugin 9.3.3, Temurin JDK 25, compile/target API 37, Build Tools 36.0.0. Gradle daemon criteria request Java 25. All repository declarations are in settings.gradle; exact application dependencies are in app/build.gradle. No dependency versions were upgraded during assembly.

Principal runtime libraries are AndroidX lifecycle/fragments/activity, AppCompat, RecyclerView, ConstraintLayout, Room and Material Components. JUnit and AndroidX Test/Espresso support verification. Dependencies retain their own licenses; consult each resolved artifact's POM and notices before distribution. Gradle wrapper files originate from Gradle and retain their embedded copyright/license headers.

A prior direct-package OSV query found no matches across 18 queried coordinates for the three recovered Android projects. This is historical, limited advisory evidence, not a complete transitive security audit. Regenerate the runtime graph and review advisories before publication.

CI uses an Ubuntu hosted runner, a pinned Java setup action, and the Android SDK command-line tools already present on that runner. It explicitly installs the required platform/build tools. SDK license acceptance remains a prerequisite; local owner acceptance does not remove a future publisher's obligation to review terms.

See [dependency license inventory](dependency-licenses.md) for the 67-coordinate runtime metadata review and the remaining exact-artifact/binary-distribution scope.
