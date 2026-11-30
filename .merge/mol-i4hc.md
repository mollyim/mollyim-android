---
id: mol-i4hc
status: closed
deps: []
links: [mol-rbee]
created: 2026-11-29T00:58:02Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Preserve passphrase lock lifecycle through app-shell changes

Upstream changed the app shell around the fork's passphrase lock: screen security remote config + Android 17 fix (da1483930b, 231b2be3b5, b6fd77c9f3, 0b393add76, e5c6df484f), process exit reasons in debuglog (2cecd4c991), locale handling (22c830df30, 93c8665f0c), telecom beta (e8a6f2d81b). Resolve AppInitialization.java, ApplicationContext.java, BaseActivity.java, MainActivity.kt, PassphrasePromptActivity.java, PassphraseRequiredActivity.java, AppAttachmentSecretStore.kt, ContactsSyncAdapter.java conflicts so: KeyCachingService unlock/lock lifecycle and timeout are preserved; PassphrasePromptActivity/CreateActivity/RequiredActivity flow works with upstream changes (biometric dialog in BaseActivity, screen security FLAG_SECURE behavior now possibly remote-config driven); WipeMemoryService and native RAM wiper stay wired; ContactsSyncAdapter keeps deferring directory refresh while KeyCachingService.isLocked(); SignalStore.isInitialized lock guard semantics are untouched; MainActivity keeps UnifiedPushDistributor wiring and removes fork-stripped payment/call-quality references against the new upstream code.

## Acceptance Criteria

Conflicted app-shell files resolved; lock/unlock flow verified by code review (PassphraseRequiredActivity gate on all fork-secured activities incl. new settings/navigation activities from the split-settings migration); no code path initializes passphrase-protected storage before unlock; screen security behavior respects Molly screen-lock settings; ContactsSyncAdapter deferral retained.


## Notes

**2026-11-29T01:04:33Z**

Additions from analysis: (1) Job.java is conflicted and carries a core invariant - MOLLY: every job is gated on the passphrase lock via MasterSecretConstraint appended in Job's constructor; resolution must keep that gating (and BaseJob.java conflict keeps fork's tracing removal decision consistent). (2) ApplicationMigrations.java auto-merged: fork's skipped migrations (PNI_IDENTITY_2 etc.) and KBS_MIGRATION_FIX retained, upstream's new MEDIA_OVERVIEW_INDEXES=178 appended with no version clash - verify only. (3) notifications/v2 NotificationBuilder/NotificationItem use fork's KeyCachingService.isLocked() (no context) and a replaced reply string; verify consistency after upstream's notification changes auto-merge. (4) PassphraseChangeActivity conflict is only the locale fixes (22c830df30) meeting a fork header change - trivial carry.

**2026-11-29T09:53:34Z**

Delivered across e8a5c66a2b, 5e7167be27 and 30227d6b2d: Job gating on MasterSecretConstraint retained; ApplicationContext keeps NetworkManager proxy init, updatePushNotificationServices, KeyCachingService unlock wiring and passphrase database opening while taking process-exit tracking, the two-listener assistant screen-security observer, locale split install and remote-config dependency init; attachBaseContext installs both preference stores before any secret access; ContactsSyncAdapter/AppAttachmentSecretStore keep locked-state guards; passphrase activities keep DynamicTheme/biometric flows. :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:36Z**

Accepted. Lock/unlock lifecycle preserved: Job gating keeps MasterSecretConstraint; ApplicationContext keeps NetworkManager proxy init, updatePushNotificationServices, KeyCachingService unlock wiring and passphrase database opening; attachBaseContext installs both preference stores before any secret access (verified under test by PreferenceStores/MissingDatabaseSecretTest); the settings gate chain AppSettingsActivity -> NavGraphHostActivity -> PassphraseRequiredActivity covers the new split-settings activities; ContactsSyncAdapter keeps the locked-state deferral (verified by MasterSecretRule in the upstream test); KeyCachingService adapted to the AppLocale rewrite with the foreground notification rebuild; WipeMemoryService and native RAM wiper stay wired; ApplicationMigrations retains fork skips with MEDIA_OVERVIEW_INDEXES appended without version clash. Full unit test suite and both release assembles pass.

**2026-11-30T11:40:05Z**

Post-acceptance review of the passphrase lock lifecycle: the gate chain, triggers and wipe path hold, with one cross-referenced exception. Verified intact: Job's constructor still appends MasterSecretConstraint.KEY (jobmanager/Job.java:53) with factory and observer registered; PassphraseRequiredActivity is unchanged apart from the moved RestoreDecisionStateUtil import; PassphraseActivity, PassphrasePromptActivity, PassphraseCreateActivity, ScreenLockController and WipeMemoryService are byte-identical to fork baseline; KeyCachingService changes are only the AppLocale migration with a MOLLY comment; 33 KeyCachingService.isLocked gates remain (notifications v2, FCM services, providers, timed events); ContactsSyncAdapter keeps the locked deferral; onCreate runs initializePassphraseLock and only onCreateUnlock opens SignalDatabase, SignalStore and the rest, so no protected storage is initialized before unlock; the settings gate chain AppSettingsActivity/NavGraphHostActivity/AppSettingsNavigationActivity are all PassphraseRequiredActivity subclasses, and every activity that was gated at fork baseline is still gated (mediaoverview/v2 and EditProfileActivity.kt newly, mediapreview removed upstream).

The exception is a locked-state crash owned by mol-rbee: RemoteConfig.initDependencies is installed only in onCreateUnlock, and SubmitDebugLogRepository's SECTIONS initializer reads RemoteConfig.internalUser unconditionally, so the debug-log screen reachable from PassphrasePromptActivity throws UninitializedPropertyAccessException while locked. Linked to mol-rbee; no change to this ticket's own criteria.
