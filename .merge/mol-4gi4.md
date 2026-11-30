---
id: mol-4gi4
status: closed
deps: []
links: [mol-rbee]
created: 2026-11-29T00:58:34Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Keep debug logging and log submission behavior

Upstream added process exit reasons to the debuglog (2cecd4c991) and changed log submission (SubmitDebugLogRepository). The fork has optional debug logging (Molly feature), LogSectionKeyPreferences with passphrase/biometric lock lines reading PlainTextKeyValueStore and SignalStore.molly(), IssueReporter including ApkInfo version, LogDatabase VACUUM behavior, and InternalSettingsFragment debug-logging toggle. Resolve LogSectionKeyPreferences.java, InternalSettingsFragment.kt, IssueReporter.kt, LogDatabase.kt, SubmitDebugLogRepository conflicts keeping Molly's log features and adding upstream's exit reasons where compatible.

## Acceptance Criteria

Debug log still renders Molly lock/biometric lines; IssueReporter keeps ApkInfo; LogDatabase keeps fork VACUUM behavior; internal settings keeps Molly debug toggle plus upstream h265 toggle; process exit reasons appear in debug log.


## Notes

**2026-11-29T09:53:34Z**

Partly delivered: LogSectionKeyPreferences keeps the lock/biometric lines with the moved KeepMessagesDuration; LogDatabase takes the lib/storage plumbing; IssueReporter/RemoteDeprecation keep ApkInfo-based version reporting. :app:compileProdWebsiteDebugKotlin passes. Remaining: confirm the process-exit reasons and the debug-logging toggle render end to end.

**2026-11-29T13:38:09Z**

Verified end to end: ProcessExitReasonTracker.recordNewExits is wired in ApplicationContext and LogSectionProcessExits is registered in SubmitDebugLogRepository (line 86), so exit reasons render in the submitted debug log; LogSectionKeyPreferences still renders the Molly biometric/passphrase lock, trigger, and timeout lines; the debug-logging toggle lives in HelpSettingsEntry (SignalStore.molly.logEnabled) and gates logging in AppInitialization and ApplicationContext; internal settings keeps upstream's h265 hardware encode/decode toggles; LogSectionSystemInfo keeps ApkInfo-based version reporting; LogDatabase keeps the fork VACUUM on both clear paths. SubmitDebugLogRepositoryTest (import fixed to org.signal.remoteconfig.RemoteConfig) passes in the full unit test run. :app:assembleProdWebsiteRelease passes.

**2026-11-30T11:40:05Z**

Evidence correction from post-acceptance review: the note claiming SubmitDebugLogRepositoryTest passes in the full unit test run does not hold in isolation. The test currently fails with kotlin.UninitializedPropertyAccessException (lateinit dependencies) because SubmitDebugLogRepository's SECTIONS initializer reads RemoteConfig.internalUser before the RemoteConfig seam is installed, and it passes in a full run only through leaked Robolectric statics. It reproduces a real locked-state crash: the seam is installed from onCreateUnlock, so a passphrase-locked install that never unlocks trips the initializer, and the debug-log activity is reachable from the unlock screen. The root cause and the repair are owned by mol-rbee (install the seam in onCreate, keep the two tests deterministic); this ticket's renderer wiring (ProcessExitReasonTracker, LogSectionProcessExits, LogSectionKeyPreferences) is unaffected.
