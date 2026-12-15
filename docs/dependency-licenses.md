# Dependency license review

This inventory describes 67 resolved debugRuntimeClasspath coordinates extracted from the prior verified dependency graph. It is a documentation review of cached vendor POM metadata, not a newly resolved graph, complete SBOM or legal clearance. Platforms/BOMs may appear alongside actual runtime artifacts. No dependency binaries are added to this source candidate.

66 entries declare Apache-2.0 by a recognized license name. The cached POM for com.google.guava:listenablefuture:1.0 does not declare a license, and its cached JAR has no embedded license/notice entry. Upstream Guava is Apache-2.0, but verify the exact artifact's provenance/notice requirements before distributing a compiled application. Do not treat a missing POM field as either permission or proof of restriction.

| Resolved coordinate | Cached POM declaration |
|---|---|
| `androidx.activity:activity:1.13.0` | Apache-2.0 |
| `androidx.annotation:annotation:1.9.1` | Apache-2.0 |
| `androidx.annotation:annotation-experimental:1.4.1` | Apache-2.0 |
| `androidx.annotation:annotation-jvm:1.9.1` | Apache-2.0 |
| `androidx.appcompat:appcompat:1.8.0` | Apache-2.0 |
| `androidx.appcompat:appcompat-resources:1.8.0` | Apache-2.0 |
| `androidx.arch.core:core-common:2.2.0` | Apache-2.0 |
| `androidx.arch.core:core-runtime:2.2.0` | Apache-2.0 |
| `androidx.cardview:cardview:1.0.0` | Apache-2.0 |
| `androidx.collection:collection:1.4.2` | Apache-2.0 |
| `androidx.collection:collection-jvm:1.4.2` | Apache-2.0 |
| `androidx.compose.runtime:runtime-annotation:1.9.0` | Apache-2.0 |
| `androidx.compose.runtime:runtime-annotation-android:1.9.0` | Apache-2.0 |
| `androidx.concurrent:concurrent-futures:1.1.0` | Apache-2.0 |
| `androidx.constraintlayout:constraintlayout:2.2.2` | Apache-2.0 |
| `androidx.constraintlayout:constraintlayout-core:1.1.2` | Apache-2.0 |
| `androidx.coordinatorlayout:coordinatorlayout:1.1.0` | Apache-2.0 |
| `androidx.core:core:1.18.0` | Apache-2.0 |
| `androidx.core:core-ktx:1.18.0` | Apache-2.0 |
| `androidx.core:core-viewtree:1.0.0` | Apache-2.0 |
| `androidx.cursoradapter:cursoradapter:1.0.0` | Apache-2.0 |
| `androidx.customview:customview:1.2.0` | Apache-2.0 |
| `androidx.drawerlayout:drawerlayout:1.1.1` | Apache-2.0 |
| `androidx.dynamicanimation:dynamicanimation:1.1.0` | Apache-2.0 |
| `androidx.emoji2:emoji2:1.3.0` | Apache-2.0 |
| `androidx.emoji2:emoji2-views-helper:1.3.0` | Apache-2.0 |
| `androidx.fragment:fragment:1.5.4` | Apache-2.0 |
| `androidx.graphics:graphics-shapes:1.0.1` | Apache-2.0 |
| `androidx.graphics:graphics-shapes-android:1.0.1` | Apache-2.0 |
| `androidx.interpolator:interpolator:1.0.0` | Apache-2.0 |
| `androidx.lifecycle:lifecycle-common:2.6.2` | Apache-2.0 |
| `androidx.lifecycle:lifecycle-livedata:2.6.2` | Apache-2.0 |
| `androidx.lifecycle:lifecycle-livedata-core:2.6.2` | Apache-2.0 |
| `androidx.lifecycle:lifecycle-process:2.6.2` | Apache-2.0 |
| `androidx.lifecycle:lifecycle-runtime:2.6.2` | Apache-2.0 |
| `androidx.lifecycle:lifecycle-viewmodel:2.6.2` | Apache-2.0 |
| `androidx.lifecycle:lifecycle-viewmodel-savedstate:2.6.2` | Apache-2.0 |
| `androidx.loader:loader:1.0.0` | Apache-2.0 |
| `androidx.navigationevent:navigationevent:1.0.0` | Apache-2.0 |
| `androidx.navigationevent:navigationevent-android:1.0.0` | Apache-2.0 |
| `androidx.profileinstaller:profileinstaller:1.4.0` | Apache-2.0 |
| `androidx.recyclerview:recyclerview:1.2.1` | Apache-2.0 |
| `androidx.resourceinspection:resourceinspection-annotation:1.0.1` | Apache-2.0 |
| `androidx.room:room-common:2.4.0` | Apache-2.0 |
| `androidx.room:room-runtime:2.4.0` | Apache-2.0 |
| `androidx.savedstate:savedstate:1.2.1` | Apache-2.0 |
| `androidx.sqlite:sqlite:2.2.0` | Apache-2.0 |
| `androidx.sqlite:sqlite-framework:2.2.0` | Apache-2.0 |
| `androidx.startup:startup-runtime:1.1.1` | Apache-2.0 |
| `androidx.tracing:tracing:1.2.0` | Apache-2.0 |
| `androidx.transition:transition:1.5.0` | Apache-2.0 |
| `androidx.vectordrawable:vectordrawable:1.1.0` | Apache-2.0 |
| `androidx.vectordrawable:vectordrawable-animated:1.1.0` | Apache-2.0 |
| `androidx.versionedparcelable:versionedparcelable:1.1.1` | Apache-2.0 |
| `androidx.viewpager:viewpager:1.0.0` | Apache-2.0 |
| `androidx.viewpager2:viewpager2:1.0.0` | Apache-2.0 |
| `com.google.android.material:material:1.14.0` | Apache-2.0 |
| `com.google.errorprone:error_prone_annotations:2.15.0` | Apache-2.0 |
| `com.google.guava:listenablefuture:1.0` | Not declared; exact-artifact follow-up required |
| `org.jetbrains:annotations:23.0.0` | Apache-2.0 |
| `org.jetbrains.kotlin:kotlin-bom:1.8.22` | Apache-2.0 |
| `org.jetbrains.kotlin:kotlin-stdlib:2.2.10` | Apache-2.0 |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0` | Apache-2.0 |
| `org.jetbrains.kotlinx:kotlinx-coroutines-bom:1.9.0` | Apache-2.0 |
| `org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0` | Apache-2.0 |
| `org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.9.0` | Apache-2.0 |
| `org.jspecify:jspecify:1.0.0` | Apache-2.0 |

## Other scopes and redistribution

- Gradle wrapper: retained headers and embedded Apache-2.0 license; copied license and upstream NOTICE in licenses/. Do not assume this covers the entire downloaded Gradle distribution's components.
- AndroidX, Material, Kotlin and declared annotation dependencies generally identify Apache-2.0 in the reviewed POMs. Preserve applicable notices when distributing their binaries.
- JUnit 4.13.2 is a test dependency under EPL-1.0. Test transitive dependencies such as Hamcrest have their own terms; no JUnit/Hamcrest binaries are bundled in this source candidate.
- AGP, annotation processors, SDK tools, JDK and CI actions belong to separate build/tool scopes. This runtime inventory is not a complete inventory of those scopes. SDK license acceptance remains personal and separate.
- Launcher resources are original project calendar/checkmark branding replacing the recovered assets; see assets/branding/coursework-planner-icon.svg. The old resources are excluded and preserved privately.

[Gradle license](https://github.com/gradle/gradle/blob/v9.5.0/LICENSE) · [AndroidX](https://developer.android.com/jetpack/androidx) · [Material license](https://github.com/material-components/material-components-android/blob/master/LICENSE) · [JUnit license](https://github.com/junit-team/junit4/blob/r4.13.2/LICENSE-junit.txt) · [Guava license](https://github.com/google/guava/blob/v18.0/COPYING).

A future APK/AAB release needs a complete resolved artifact/notice review across the actual release graph, including exact-artifact follow-up above. This inventory does not relicense dependencies under the project MIT grant.
