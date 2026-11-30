---
id: mol-rhzq
status: closed
deps: []
links: []
created: 2026-11-29T00:57:48Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Reconcile keyvalue classes with :lib:storage refactor

Upstream created :lib:storage and moved/converted keyvalue classes (71a9f276ee, 23bc45416d, be29234be0, 11e19a8907, 826a15fbe7, 58eb5bc09d, c4e6a3e6c4, c4b0ed3839 change listeners, 592c8c70cb core:models merge, 4908c0a62a PinHashUtil). The fork keeps app-side value classes: MollyValues, UnifiedPushValues, ApkUpdateValues, ProxyValuesExt, PinValuesExt, EmojiValuesExt, StorageServiceValuesExt, a rewritten SettingsValues and MiscellaneousValues, a gutted app-side ProxyValues (replaced by NetworkManager), deleted PaymentsValues, and SignalStore with isInitialized lock guard, unifiedpushValues and mollyValues replacing callQualityValues. Resolve SignalStore.kt, MiscellaneousValues.kt, SettingsValues.kt, PaymentsValues.kt conflicts; remove stale old-path duplicates left by renames (e.g. app-side ProxyValues.java, OnboardingValues.java, TooltipValues.java, UiHintValues.java) after carrying their fork deltas to the new lib/storage locations or fork-owned extension files; keep PlainTextKeyValueStore biometric/passphrase lock preferences intact; keep SignalStore.isInitialized semantics (locked store) used by RemoteConfig and others; keep MasterSecretRule wiring in SignalStoreRule.kt; keysToIncludeInBackup must include unifiedpush and molly values.

## Acceptance Criteria

Build compiles with one canonical location per keyvalue class; no stale old-path keyvalue files remain; SignalStore exposes mollyValues/unifiedPushValues/apkUpdateValues with lock-safe isInitialized guard; payments values stay absent; SignalStoreRule retains MasterSecretRule wiring; app unit tests for settings view models pass or are corrected with fork entries.


## Notes

**2026-11-29T09:53:34Z**

Delivered in 6974f140c8 and refined in 30227d6b2d: SignalStore keeps unifiedPushValues/mollyValues with the locked-store isInitialized guard; app-side PlainTextKeyValueStore restored with SecurePreferenceManager backing; lib/storage PlainTextKeyValueStore gains a mandatory preferences-provider seam (no raw prefs fallback) and legacyPreferences() for migrations; lib/storage DatabaseSecretProvider keeps the fail-closed missing-secret guard; OnboardingValues carries the stories card set, TooltipValues/UiHintValues drop removed prompts, PaymentsValues stays the neutered stub, SettingsValues keeps the fork key set/theme/lock defaults plus upstream's screen-security flow; stale old-path keyvalue files deleted. :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:36Z**

Accepted. One canonical location per keyvalue class after this session's repairs: the stale app crypto/DatabaseSecretProvider is deleted (every consumer uses the lib/storage provider with the fail-closed MOLLY guard, asserted by MissingDatabaseSecretTest), stale old-path keyvalue files are gone, and the fork's keyvalue tests import the lib/storage classes. SignalStore exposes mollyValues/unifiedPushValues/apkUpdateValues behind the locked-store isInitialized guard; PaymentsValues stays the neutered compat stub; SignalStoreRule retains the MasterSecretRule wiring and now installs both preference views via PreferenceStores; SignalStore.keysToIncludeInBackup includes molly and unifiedpush (UnifiedPushValues itself excludes device credentials from backups exactly as at fork-baseline); MollyValues keeps the SignalStoreList blob encoding for passphrase-lock triggers. Full unit test suite (incl. all keyvalue and settings view model tests) passes.
