---
id: mol-c81w
status: closed
deps: []
links: []
created: 2026-11-29T00:58:34Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Integrate registration and linked-device changes

Upstream changed registration (captcha 403 handling 2be641e6e6, RegistrationViewModel/AppRegistrationNetworkController RequestResult migration, SVR/provisioning crypto delegated to libsignal 07761fa0e1, legacy SVR2 empty allowed a4c55fa7f0, :lib:locale 22c830df30, recovery sheet navigation 13df547d9b) and linked devices (aae411afcf entries, AddLinkDeviceFragment/LinkDeviceFragment diverged navigation with intro bottom sheet). The fork restricts linked devices for UnifiedPush availability and diverged linkdevice fragments (safeNavigate to LinkDeviceIntroBottomSheet, linkWithoutQrCode handling). Resolve linkdevice fragment conflicts keeping Molly's linked-device warnings/flow, and ensure feature/registration merges cleanly (module has no mollyify tags; English strings there are untagged).

## Acceptance Criteria

LinkDevice fragments resolved with fork navigation/warnings intact; registration module compiles and captcha 403 behavior merged; no mollyify run on feature/registration (verify only tagged modules processed by updateTranslationsAll).


## Notes

**2026-11-29T09:53:34Z**

Delivered in 44c82f6deb and refined in 30227d6b2d: linked devices take upstream's rewritten biometric/wake-lock screens with Molly's education sheet offering scan or link-without-QR, the manual-entry screen, and the graph actions; the duplicate Java edit-profile activity and legacy fragment/graph are removed. :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:54Z**

Accepted with one correction to the ticket's guidance note: feature/registration's English strings base has carried mollyify tags since fork-baseline (20 tags; the repository documentation predates that), so updateTranslationsAll processing feature/registration translations is required by the tag mechanism, not a violation — the run processed exactly the four tagged modules (app, feature/app-settings, feature/media-send, feature/registration) and no untagged one. Linked devices take upstream's rewritten biometric/wake-lock screens with Molly's education sheet (scan or link-without-QR), manual entry, and graph actions; the duplicate Java edit-profile activity and legacy fragment/graph are removed; registration compiles and the captcha 403 handling is merged; both release variants assemble.
