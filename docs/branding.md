# Launcher branding

Original project artwork: off-white calendar outline and cyan completion mark on navy #172b42 and slate #193b60; accent #22D3EE. No initials or text are embedded. Editable source: [SVG](../assets/branding/coursework-planner-icon.svg).

Android uses separate 108dp vector foreground/background and a monochrome resource. The mark stays within the adaptive safe area. Normal/round adaptive XML resources are referenced by the manifest. Matching PNG fallbacks are provided at 48/72/96/144/192 pixels; the normal fallback has rounded transparent corners and the round fallback has a circular alpha mask. The original resource set is preserved privately and excluded from this candidate.

The API37 ARM64 launcher was actually inspected, and LauncherIconTest resolves/draws both adaptive resources and checks the manifest icon reference. Fallback dimensions/transparency were inspected locally. Other OEM masks and actual pre-26 runtime behavior are not established; this app declares minSdk26. This original artwork is covered by the owner-approved MIT scope.
