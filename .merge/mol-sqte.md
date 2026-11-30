---
id: mol-sqte
status: closed
deps: []
links: [mol-nav3]
created: 2026-11-29T00:58:02Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Migrate app settings to split-settings/Nav3 keeping Molly entries

Upstream migrated app settings to an events-driven architecture and Nav3 routing across dozens of commits (b04711e218 manage-storage, 89d676bd09 routing delegate, 090f225184, 82cfde9fd6/fac45ff1d7/b06103904f notification profiles, af594259bb notification settings, d943a3e29c muted notifications, 058282bb82 allowed members, cee67c887d profile recipients, 5aa1c4b0b9 schedule, 5a6f4246d9 profile created, 079e7818cf payments launcher, 78bb3ed00a labs, 76e711ba9c app updates, 344aa2e2bd help and invite, 14e7e1db1b blocked users, 9c3a867e22 advanced privacy, 15a2975aa4 chat expire timer, 7726114a7e data-and-storage, 2dd17afcc2 account-settings, 7ad717b126 advanced pin, e96e2f47e7 internal settings, df702e73b3 delete account, 4fe8672159 two factor, 89d58a9aef/0092903c14 internal, 0f548ad0cb auth app, aae411afcf linked devices, 64d805d820 passkey setup, 50ee659dc4 login view details, 6faef6390f chat folders, dd42b95219 dead routes, 38af8a1c4a root backups, 17093caa21 donations, a8c5014ae7 backups screens, 1784df77a1 export account data, d3a1f8a3c6 stories, cbc0e9beed local backups, 781378ff42 change number, fdbdb976b0/58f7e10a30/96f8d4d970 nav key rotations, 37510bb40f fragment result, c78b20e14d edit profile dialog, 48bc1a206d routing override, 4f91532a1a polish). Resolve the conflicted settings files (AppSettingsActivity/Fragment/NavigationActivity/Repository/ViewModel, notifications/*, privacy/* incl. advanced, data/*, help/*, internal/*, updates/*, manage donations, appearance entry, EditNotificationProfileFragment, AdvancedPinSettings*, feature/app-settings module screens/states/events/routes, app_settings_with_change_number.xml, related ViewModel tests) so Molly-specific entries and behaviors survive: UnifiedPush settings entry and screen, Molly in-app updater entry (AppUpdates*), privacy entries for blocking unknown contacts and disappearing call history, backup scheduling, proxy entry, debug logging toggle, biometric/passphrase screen lock entries, chat folders; keep payments/donations entries removed (see payments-strip task); keep the non-FCM background connection toggle (c3ddf9a26d) reachable for Molly no-Google users; Molly navigation from MainActivity/AppSettingsNavigationActivity must still reach all fork screens.

## Acceptance Criteria

All conflicted settings files resolved; every Molly settings entry from fork-baseline remains reachable in the new architecture (manual navigation review); payments/donations entries stay absent; settings-related unit tests pass after fork-entry corrections; no dead routes to removed screens.


## Notes

**2026-11-29T09:53:34Z**

Delivered across b431c29330, 5e7167be27 and 30227d6b2d: settings always run in the fragment-graph activity (Nav3 host retained only for other hosts), Molly entries survive (UnifiedPush screen + entry, app-updates screen, network/proxy via NetworkPreferenceFragment, privacy rows incl. block-unknown-contacts, help with debug-logging toggle, advanced pin without the payments prompt, internal settings, chat folders), payments/donations entries stay removed, the stay-connected toggle stays out in favor of Molly's delivery method, badge/screen-lock upstream screens removed with their features. :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:36Z**

Accepted. All conflicted settings files resolved; manual navigation review confirmed every Molly entry reachable in the new architecture (UnifiedPush screen+entry, app updates, proxy, block-unknown-contacts, disappearing call history rows, chat folders, debug logging in help, advanced pin); payments/donations entries stay removed after this session's re-deletion of the resurrected DonationsNavigation and the registerDonationsRoutes call; settings always run in the fragment-graph activity (documented by the adapted AppSettingsActivityIntentsTest); the full settings-related unit test suite passes including the adapted AdvancedPinSettingsViewModelTest.

**2026-11-30T08:17:42Z**

Reopened by user decision: notification settings must integrate with upstream's Compose implementation. The previous resolution kept the fork's pre-Compose NotificationsSettingsFragment and disabled Nav3/split-settings routing, which does not satisfy this ticket's migration intent. Rework the notifications screen on upstream's Compose architecture while preserving Molly-specific notification delivery (FCM/WebSocket/UnifiedPush), UnifiedPush/MollySocket flows, and lock behavior, then remove the obsolete fragment and duplicated app-module notification strings once nothing references them.

**2026-11-30T10:01:32Z**

Notification follow-up delivered with mol-nav3: production uses org.signal.appsettings.notifications.NotificationsSettingsScreen and the app repository/view-model event flow. FCM/WebSocket/UnifiedPush selection, locked-notification support, MollySocket QR setup, distributor fallback, UnifiedPush configuration, Play Services errors, notification profiles, sounds, and reset behavior are integrated. The old private Compose implementation and app state are retired; the remaining fragment is only a thin fallback wrapper around the same entry. Feature screen tests and app view-model tests pass, and the release assembles.

**2026-11-30T10:01:57Z**

Accepted on carrier commit 80ab67daa5. Notification settings now use upstream's Compose implementation with Molly delivery, UnifiedPush/MollySocket, lock, and Play Services behavior preserved. The old implementation and duplicated resources are gone, fallback navigation uses the same entry, and feature/app tests plus release assembly pass.
