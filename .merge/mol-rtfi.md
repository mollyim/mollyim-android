---
id: mol-rtfi
status: closed
deps: []
links: []
created: 2026-11-29T00:58:17Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Resolve AndroidManifest against upstream service and activity changes

Resolve app/src/main/AndroidManifest.xml (conflicted; merge stages .hangar/stages/app/src/main/AndroidManifest.xml/*). Upstream added/changed: telecom beta declarations (e8a6f2d81b), portrait requirement fix (0fe0e89254), intent-extra hardening (83cbeb1f74), locale config for per-app language (93c8665f0c), new split-settings activities and navigation, screen security. Molly declares KeyCachingService, WipeMemoryService, UnifiedPushReceiver, UnifiedPushDefaultDistributorLinkActivity and its own updater/launch configuration, and removes payment/Google-billing declarations. Produce a manifest that registers every upstream service/activity/receiver the merged code actually uses, keeps all Molly components, keeps Molly launch modes and disabled-components, and drops components whose code was fork-removed.

## Acceptance Criteria

Manifest resolved with all Molly components present and all upstream components referenced by merged code present; no references to activities/services removed by the fork (payments/Google Pay/Stripe/call quality); merges cleanly with aapt/manifest checks during build.


## Notes

**2026-11-29T09:53:34Z**

Delivered in fc6f0cf205: the manifest takes upstream's screen-capture detection permission and keeps every Molly component (KeyCachingService, WipeMemoryService, UnifiedPush receiver and distributor link, NetworkSettingsActivity, passphrase activities). No conflict markers remain anywhere in the tree.

**2026-11-29T13:41:54Z**

Accepted. The main manifest keeps every Molly component (KeyCachingService, WipeMemoryService, UnifiedPush receiver and distributor link, NetworkSettingsActivity, passphrase activities) and takes upstream's screen-capture detection permission with no references to fork-removed payments components; aapt/manifest linking passes in both full release assembles. The upstream debug manifest was adapted to the fork's theme naming (Theme.Signal.DayNight.NoActionBar) so debug builds link as well.
