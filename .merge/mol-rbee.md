---
id: mol-rbee
status: closed
deps: []
links: [mol-4gi4, mol-i4hc]
created: 2026-11-29T00:57:48Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Carry RemoteConfig into lib/remote-config with locked-store guards

Upstream moved RemoteConfig into its own module (4bb9ff8853, 62ef02bb9a) and rotated/added flags: screen security (da1483930b, 66ef088c51, 8411cd3c14), calling h265 (9378c228a1), smart flushing (b9dc9fd6e4), settings split screen (96f8d4d970, 58f7e10a30), media overview (847adc1e70), hidden contact (a61f546bea), donate flags. The fork's RemoteConfig guards initialization against the locked SignalStore (tryInitialize returning empty maps before unlock, debugDiskValues/debugPendingDiskValues guards) and drops retryReceipt helpers. Resolve lib/remote-config/src/main/java/org/signal/remoteconfig/RemoteConfig.kt conflicts so the lock guards survive the module move, RemoteConfigApi RequestResult migration (92b267fb16) does not read the store before unlock or bypass proxy routing, and app callers compile against the new module.

## Acceptance Criteria

lib/remote-config RemoteConfig.kt resolved with fork lock-guard behavior (no store reads before SignalStore.isInitialized); all app usages of RemoteConfig compile; no duplicate RemoteConfig class paths remain; remote-config fetch goes through the fork network stack.


## Notes

**2026-11-29T01:04:33Z**

Mechanism note from analysis: upstream's lib/remote-config RemoteConfig reads config through an injected RemoteConfigDependencies interface (initDependencies; dependencies.remoteConfigValues.currentConfig/pendingConfig/lastFetchTime, enqueueRefresh, remoteConfigApi). The fork's SignalStore.isInitialized lock guard cannot be imported from the lib module - express the locked-store guard through the app-provided dependency implementation (e.g. values provider returning empty/safe state before unlock) so tryInitialize/debugDiskValues semantics survive. fcmMayHaveMessagesNotificationKillSwitch was removed by both fork and upstream - that conflict block resolves to upstream's new callingFieldTrialSmartFlushing flag.

**2026-11-29T09:53:34Z**

Delivered in e6d126d0d7 and refined in 30227d6b2d: RemoteConfigDependencies gains isValuesAvailable (AppRemoteConfigDependencies reports SignalStore.isInitialized), tryInitialize and the debug disk readers use it, the may-have-messages kill switch stays removed, upstream's calling smart-flushing flag is taken. :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:36Z**

Accepted. lib/remote-config is the only RemoteConfig object; RemoteConfigDependencies.isValuesAvailable (backed by SignalStore.isInitialized) gates tryInitialize and the debug disk readers, verified by the passing RemoteConfigInitializationTest (internal user falls back without initializing an unavailable store, flags use declared defaults, lazy init after store availability). The may-have-messages kill switch stays removed, upstream's calling smart-flushing flag is taken, and the fetch path compiles through the fork network stack. Both release variants assemble.

**2026-11-30T11:35:51Z**

Reopened by post-acceptance review: the acceptance claim that RemoteConfigInitializationTest verifies the lock guard does not hold. Run in isolation today:

  :app:testProdWebsiteDebugUnitTest --tests '*RemoteConfigInitializationTest*'  -> 4/4 FAIL
  :app:testProdWebsiteDebugUnitTest --tests '*SubmitDebugLogRepositoryTest*'   -> 1/1 FAIL

Both die with kotlin.UninitializedPropertyAccessException: lateinit property dependencies has not been initialized, from RemoteConfig.tryInitialize (RemoteConfig.kt:91), reached via RemoteConfig.internalUser (RemoteConfig.kt:767) and via SubmitDebugLogRepository's SECTIONS static initializer. Cause: RemoteConfig.initDependencies is now a precondition for every accessor, and neither test installs it. RemoteConfigInitializationTest deliberately injects no SignalStore, and its setUp only resets flags (resetRemoteConfig), so the first accessor read trips the lateinit before the isValuesAvailable guard can be evaluated. The tests can therefore pass in a full run only through Robolectric sandbox static leakage from a class that used SignalStoreRule, which is not deterministic and is the same defect class the merge repaired elsewhere (PreferenceStories, PartAuthorityUris/AppDependencies init).

Not a production defect: ApplicationContext.onCreate installs AppRemoteConfigDependencies (ApplicationContext.java:546) before app code reads config, and make-dependencies-nullable would trade a loud failure for silent defaults, which is the wrong direction for a lock-related guard.

Proposed repair, deterministic setup rather than product change:
- RemoteConfigInitializationTest.setUp: RemoteConfig.initDependencies(AppRemoteConfigDependencies) before resetRemoteConfig(); isValuesAvailable stays false until installSignalStore(), so all four tests keep their meaning (defaults without store, lazy init once the store appears).
- SubmitDebugLogRepositoryTest.setUp: same one line, so building log sections while locked does not depend on leaked statics.
- Verify each class in isolation and then the full suite.

Open question for the reviewer: whether to keep the init seam visible to tests via a shared test rule instead of per-class initDependencies calls.

**2026-11-30T11:39:51Z**

Correction to the previous note: this is a production defect, not only test wiring. The earlier claim that ApplicationContext.onCreate installs AppRemoteConfigDependencies before app code reads config is wrong about the ordering: onCreate() calls only SqlCipherLibraryLoader, DynamicTheme, ScreenLockController, installDependencyProviders and initializePassphraseLock(); RemoteConfig.initDependencies runs from initializeRemoteConfigDependencies(), which is a blocking step of onCreateUnlock() (ApplicationContext.java:232 and :545) and therefore never runs while a passphrase-locked install stays locked.

Locked-state path that crashes today:
- SubmitDebugLogRepository's static initializer builds SECTIONS and calls RemoteConfig.internalUser() unconditionally (SubmitDebugLogRepository.java:100).
- RemoteConfig.internalUser is a Config.getValue delegate: when tryInitialize returns false it evaluates transformer(null), which reads dependencies.isInternalBuild (RemoteConfig.kt:774). With no seam installed, the read on dependencies throws kotlin.UninitializedPropertyAccessException before the isValuesAvailable guard can answer.
- SubmitDebugLogActivity extends BaseActivity, so it is not passphrase-gated, and PassphrasePromptActivity.java:156 launches it from the locked screen. Tapping "submit debug log" on the unlock screen therefore crashes.

At fork baseline the same SECTIONS line existed (d0f41c7e54 SubmitDebugLogRepository.java:97) and was safe because the fork's RemoteConfig answered from SignalStore.isInitialized and returned the default while locked. The merge kept the call site but moved the readiness decision behind a seam that is not installed until unlock. Rendering the section itself is fine (LogSection.getContentLocked returns "<not available>"), so the defect is class initialization, not content.

The failing SubmitDebugLogRepositoryTest `section initialization does not require SignalStore while locked` faithfully reproduces this: it runs with no store and no seam, exactly the locked process state.

Proposed repair:
1. Product: call RemoteConfig.initDependencies(AppRemoteConfigDependencies.INSTANCE) from onCreate() before initializePassphraseLock() (the adapter is fully lazy: isValuesAvailable is SignalStore.isInitialized, remoteConfigValues is only reached when that is true, remoteConfigApi only in refresh()), and drop the duplicate from onCreateUnlock's blocking list. RemoteConfig then behaves as at fork baseline from process start: readable while locked, defaults, never throws.
2. Tests: install the seam in RemoteConfigInitializationTest.setUp and SubmitDebugLogRepositoryTest.setUp so both are deterministic in isolation, with no store injected, so their assertions keep their meaning.
Rejected alternative: making the seam nullable trades this loud failure for silent defaults in production; the guard exists to make an unavailable store benign, not to make a missing installation benign.

**2026-11-30T13:47:42Z**

Repair delivered: ApplicationContext.onCreate now installs the lazy AppRemoteConfigDependencies adapter before initializePassphraseLock, and onCreateUnlock no longer defers that installation. Locked-screen RemoteConfig reads therefore return defaults without touching SignalStore. Both affected test classes install the same adapter explicitly and now pass independently: :app:testProdWebsiteDebugUnitTest --tests '*RemoteConfigInitializationTest*' (4/4) and --tests '*SubmitDebugLogRepositoryTest*' (1/1). Full-suite verification remains pending.

**2026-11-30T14:13:44Z**

Accepted after repair 9a37d93f00. RemoteConfig's lazy app adapter is installed from ApplicationContext.onCreate before the passphrase lock can expose locked-screen actions, while isValuesAvailable still prevents SignalStore reads until unlock; onCreateUnlock no longer installs it late. RemoteConfigInitializationTest passes 4/4 in isolation and SubmitDebugLogRepositoryTest passes 1/1 in isolation, including section initialization with no store. The combined full :app:testProdWebsiteDebugUnitTest run is green: 5162 tests, 0 failures/errors (56 skipped). Existing accepted module/fetch/proxy criteria are unchanged.
