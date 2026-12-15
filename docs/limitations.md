# Verification boundaries and remaining work

- Declared minimum API 26 has not been executed. API 37 ARM64 is the verified emulator target.
- Activity recreation and rotation are tested; actual OS process death, interrupted course creation across that boundary, and retry deduplication are not established. A completed insert followed by a lost completion notification can make a manual retry ambiguous. Course codes are not unique identifiers; duplicate labels are permitted.
- Course dialogs disable controls and cancellation while their model reports pending. Each dialog owns its CourseViewModel. This protects repeated taps in that live instance, not cross-process idempotency.
- AssignmentListViewModel exposes a single latest operation event while tracking pending row IDs. A regression now verifies two completed writes clear pending IDs without a screen observer. Each operation is observed until completion, with cleanup when the model is cleared. Notifications still represent the latest event, not a durable queue; concurrent completion messages can be coalesced or superseded. Database state and transient notification delivery are distinct.
- Repository validation already rejects out-of-range priorities; an existing regression covers priority 3. UI behavior for externally corrupted persisted priority values is not comprehensively verified.
- Backup is enabled with default extraction rules. Device/cloud backup and restore have not been exercised. Do not store sensitive information without deciding and testing an explicit backup policy.
- Lint warnings remain, including dependency update notices and unused resources. No dependency upgrade was required for the verified baseline.
- Screenshots and recording contain synthetic data. The application has no account, synchronization or encrypted-storage feature.

No architectural rewrite is included. These limits must remain visible in release documentation.
