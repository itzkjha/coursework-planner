# Continuous integration status

[Workflow source](../.github/workflows/verify.yml). This is prepared configuration, not a hosted pass. No badge implies success.

## Actual job

Temurin Java 25 is installed. The workflow checks ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager exists, installs platforms;android-37.0, build-tools;36.0.0 and platform-tools, then invokes assembleDebug testDebugUnitTest lintDebug. No emulator or instrumentation step is present.

The job uses ubuntu-24.04, a 20-minute timeout, contents: read, push/pull_request/workflow_dispatch triggers and checkout with persist-credentials: false. No deployment, signing secret or publication step exists. Python 3.12/Ubuntu execution is configured, not locally proven by the macOS Python 3.9.6 results.

## Immutable action references

- actions/checkout v7.0.1: `3d3c42e5aac5ba805825da76410c181273ba90b1` ([official release](https://github.com/actions/checkout/releases/tag/v7.0.1)).
- actions/setup-java v6.3.0: `d1374f8ac74474200d16ef8ecee22c7ae7a51880` ([official release](https://github.com/actions/setup-java/releases/tag/v6.3.0)).

Pins were rechecked against official tag commits. Their definitions use Node 24, so a compatible current hosted runner is required; self-hosted runners need their own compatibility review. Local YAML/structural validation checks permissions, triggers, pin format and steps, but does not emulate GitHub or prove action internals. actionlint was unavailable. No remote workflow was created or triggered.

[Hosted runner reference](https://docs.github.com/en/actions/reference/runners/github-hosted-runners) · [Ubuntu 24.04 image tools](https://github.com/actions/runner-images/blob/main/images/ubuntu/Ubuntu2404-Readme.md).

The SDK package path was verified against installed metadata and Google's repository2-3.xml; older listings omit it. The job depends on the runner providing the sdkmanager path and appropriate SDK licenses. It fails rather than guessing a package alias. These prerequisites still need a real hosted run. See [setup](setup.md).
