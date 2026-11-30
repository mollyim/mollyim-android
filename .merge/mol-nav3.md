---
id: mol-nav3
status: closed
deps: []
links: [mol-sqte]
created: 2026-11-30T08:24:20Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Adopt upstream settings architecture

The v8.37.3 merge kept app settings in the old fragment graph and disabled `RemoteConfig.useAppSettingsNavigation` in `AppSettingsActivity`, because several Molly screens had not been ported to the split-settings/Nav3 and feature-module Compose architecture. That avoided a large migration, but it preserves duplicate implementations (notifications, app updates), leaves upstream feature-module tests covering unused screens, and guarantees repeated conflicts in future merges.

Decision: accept upstream's settings redesign to minimize maintenance. Revert the fragment-graph bypass and migrate the fork's settings surfaces to the upstream host/route architecture, porting Molly-specific behavior into the feature-module Compose screens.

## Scope

- Restore upstream `RemoteConfig.useAppSettingsNavigation` routing in `AppSettingsActivity` and `getIntentForStartLocation`; remove the MOLLY forced-fragment-host decision and let `AppSettingsNavigationActivity` host settings when upstream enables it.
- Notifications: make the production entry use `org.signal.appsettings.notifications.NotificationsSettingsScreen` and its upstream state/event/view-model flow. Port Molly behavior: delivery method (FCM/WebSocket/UnifiedPush), UnifiedPush distributor and MollySocket QR flow, notify-while-locked, and the Play Services problem route. Remove the old app-module `NotificationsSettingsFragment`/`ViewModel` when unused and delete duplicated app-module strings/arrays/colors (`preferences__default`, etc.).
- App updates: make the production entry use `org.signal.appsettings.updates.AppUpdatesSettingsScreen` and its upstream state/event/view-model flow, carrying Molly's `ApkInfo`/`ApkUpdateValues`/build-flag behavior. Remove the fork-local `AppUpdatesSettingsFragment`/`ViewModel` and its private screen when unused.
- Audit every remaining settings entry that hosts a fork-local fragment or bypasses the Nav3 route; migrate it to the upstream entry/screen where one exists. Keep only genuinely fork-only screens (such as proxy, UnifiedPush, and internal playgrounds) and expose them through the new host/routes rather than a global bypass.
- Restore or adapt upstream tests so they exercise production screens. Remove tests or skips that exist only because the old screens were retained.
- Remove MOLLY comments that document the bypass.

## Acceptance Criteria

- `AppSettingsActivity` no longer forces the fragment graph; upstream routing-flag behavior is restored.
- Notifications and app updates production entries use feature-module Compose screens with Molly behavior parity, and no production code references the retired app-module screens.
- Every Molly settings entry remains reachable under the upstream host, including UnifiedPush, app updates, proxy, block-unknown-contacts, screen lock, debug logging, chat folders, and notification profiles.
- No duplicated notification/updater strings or resources remain in the app module; no dead old screens or orphaned tests remain.
- Upstream feature-module screen tests cover the production implementations; relevant unit and navigation tests pass.
- Builds pass: `:app:compileProdWebsiteDebugKotlin`, settings-related tests, and at least one release assemble.
- Manual navigation review confirms parity with the fork-baseline settings.

## Notes

**2026-11-30T08:24:20Z**

Created to revert the fragment-graph decision from `9329979767` and the keep-old-screen choices recorded in mol-sqte. Mol-sqte remains the notification-specific follow-up; this ticket covers the broader settings architecture and the app-updates duplicate. Related commits: `9329979767` (fragment-graph bypass), `228a934b1a` (old notification/updater entries), `af594259bb` (upstream notification migration).

**2026-11-30T10:01:32Z**

Delivered the upstream settings architecture: AppSettingsActivity again honors RemoteConfig.useAppSettingsNavigation and forwards direct launches; notifications and app updates use feature-module Compose state/event/screens with thin fragment wrappers only for the fallback host. Nav3 registers Play Services, UnifiedPush, NetworkRoute, and DataAndStorage Proxy routes. Molly delivery/lock/MollySocket/distributor behavior and updater beta/build-flag/ApkInfo behavior are preserved. Retired duplicate screens, states, strings, arrays, and stale tests were removed; Molly strings2 translations moved with the screens. updateTranslationsAll completed with no generated diff. Manual route review covers UnifiedPush, updates, proxy, block-unknown, passphrase/biometric lock, debug logging, chat folders, and notification profiles. Checks passed: :app:compileProdWebsiteDebugKotlin, :feature:app-settings:testDebugUnitTest (558 tests), targeted app settings tests, and :app:assembleProdWebsiteRelease.

**2026-11-30T10:01:57Z**

Accepted on carrier commit 80ab67daa5. Every acceptance criterion is satisfied: upstream flag routing is restored; production notifications/updater entries are feature Compose implementations; all Molly routes reviewed are registered; retired resources and orphaned tests are removed; 558 feature tests and targeted app settings tests pass; debug Kotlin compilation and prodWebsiteRelease assembly pass. No conflict stage entries exist.
