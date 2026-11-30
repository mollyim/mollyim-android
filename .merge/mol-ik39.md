---
id: mol-ik39
status: closed
deps: []
links: []
created: 2026-11-29T00:51:05Z
type: task
priority: 0
assignee: parent
tags: [merge]
---
# Integrate upstream into mollyim-android

Integrate the immutable upstream target while preserving Molly behavior.

## Acceptance Criteria

- Fork-required behavior is preserved while upstream changes are integrated.
- Required repository checks assigned to the merge session pass.
- All descendant Tickets are closed and no conflict stage entries remain.

## Identity

format-version: 1
repository: mollyim-android
carrier-branch: work
merge-start: 116849e64a7a
fork-baseline: d0f41c7e54fb
upstream-baseline: 515db93fb482
upstream-target: 2dd57038758b
park-commit: 116849e64a7a

## Notes

**2026-11-29T13:43:10Z**

Root risk-triage (all descendants closed): (1) The resurrection class of defects — the parked merge revived fork-deleted files — was swept beyond the build-breaking cases: the payments/donations/gift/call-quality domains are clean against fork-baseline, and the full-tree fork-absent/upstream-present/present-at-HEAD scan's remainder is legitimately new upstream feature code; aapt links every layout so no silent resource-level resurrection survives the release build. (2) The silent auto-merge risks recorded in analysis were each re-verified in their owning tasks before closure. (3) Cross-cutting interactions examined: the automatic screen-security flag is strictly subordinate to Molly's setting and consistent with the app-shell lock flow; the settings-host decision is consistent across code, manifest, and tests; lib/locale's split-install path is stubbed through core-gms with splits off for APK distribution and the new dependency graph passes R8 and dependency verification. (4) Upstream tests relying on Robolectric sandbox static leakage were made deterministic (PreferenceStores helper, explicit PartAuthorityUris/AppDependencies init). Residual risks recorded here: instrumented/screenshot tests cannot run in this environment (no device toolchain; fork androidTest already deviates from upstream and is self-contained); the reproducible-build Docker environment was not exercised (repository guidance states a local toolchain cannot reproduce releases); the staging variant configures but was not fully assembled. None of these is a behavioral defect in the merged tree.

Root acceptance: every descendant Ticket is closed (19/19 non-root); git ls-tree -r --name-only HEAD -- .hangar/stages prints no unresolved stage entries (the directory tree is empty); every repository check assigned to this merge has passed — :app:compileProdWebsiteDebugKotlin, full :app:testProdWebsiteDebugUnitTest (5126 tests green), :app:assembleProdWebsiteRelease and :app:assembleProdStoreRelease complete with R8 and dependency verification, :app:checkGmsCompatibility, ./gradlew -q :app:printVersion reports 8.37.3-1/178601, updateTranslationsAll committed as one reviewed changeset, updateColors clean; all root acceptance criteria are satisfied.

**2026-11-30T09:03:15Z**

Reopened: the settings-migration decision was rejected. mol-sqte is reopened for the notification-specific follow-up, and mol-nav3 is open to adopt upstream's settings architecture, restore the Nav3 routing, migrate notifications and app updates to the feature-module Compose screens, and remove the old fragment-graph bypass. The root acceptance criterion that all descendant tickets are closed no longer holds.

**2026-11-30T10:02:37Z**

Follow-up risk triage after the externally reopened settings decision: the Nav3 host, direct Play Services launch, fallback wrappers, and Molly-only Network/UnifiedPush routes now use one coherent architecture. Notification delivery changes still call updatePushNotificationServices and reset the existing network stack; no proxy bypass was introduced. AppSettingsNavigationActivity remains PassphraseRequiredActivity, so the new production path retains Molly's lock gate. Resource moves preserve existing strings2 translations and updateTranslationsAll produced no unexpected diff. Payments/donations remain unregistered. Cross-checking child risks found no new confirmed defect and no additional work to reopen. Previous residual environmental risks remain: no instrumented/device or reproducible-Docker run was performed.

Root acceptance: all 20 non-root descendants are closed; git ls-tree -r --name-only HEAD -- .hangar/stages prints no entries; version remains 8.37.3-1/178601. Earlier merge checks remain accepted, and the reopened settings work adds passing :app:compileProdWebsiteDebugKotlin, all 558 :feature:app-settings:testDebugUnitTest tests, targeted app settings/view-model/host-intent tests, updateTranslationsAll, and :app:assembleProdWebsiteRelease with R8/resource shrinking. All root criteria and residual-risk recording requirements are satisfied.

**2026-11-30T11:29:09Z**

Reopened on human review instruction: the post-acceptance review of mol-rhzq (keyvalue / lib/storage) found that the app-side PlainTextKeyValueStore keeps a second implementation of eight keys and accessors that duplicate org.signal.storage.keyvalue.PlainTextKeyValueStore on the same encrypted preferences file, with no production caller using the app-side copies, and that every entry point must therefore initialise two stores. The duplicate-secret accessors are the class of defect that later produces a wrong-store write, so the accepted state is not final. mol-j4wf owns the deduplication (keep both classes, keep one implementation and one init). The root acceptance criterion that every descendant is closed no longer holds; earlier merge checks remain accepted, and the previous residual risks (no instrumented/device or reproducible-Docker run) are unchanged.

**2026-11-30T14:25:28Z**

Follow-up risk triage after the RemoteConfig and preference repairs: early RemoteConfig dependency installation evaluates only the lazy adapter and SignalStore.isInitialized while locked; persisted values, refresh jobs, and the network API remain unreachable until their normal unlocked paths, so neither the encrypted store nor proxy routing is bypassed. The single lib/storage preference initialization still runs in attachBaseContext before DynamicTheme, AppLocale, secret providers, or locked-screen reads. Molly's supplement retains no preferences copy, the plaintext filter and raw language key are stable, fail-closed secret handling and V1 backup records are regression-tested, and the two initialization changes do not introduce a new cross-cutting defect. No child needs reopening. Residual environmental risks remain unchanged: no instrumented/device or reproducible-Docker run was performed.

Root acceptance: all 20 non-root descendants are closed; git ls-tree -r --name-only HEAD -- .hangar/stages prints no entries. Earlier accepted merge checks remain valid. The follow-ups add passing isolated RemoteConfigInitializationTest and SubmitDebugLogRepositoryTest runs, keyvalue/missing-secret/full-backup tests, a full :app:testProdWebsiteDebugUnitTest run (5162 tests, 0 failures/errors, 56 skipped), and :app:assembleProdWebsiteRelease. ./gradlew -q :app:printVersion remains 8.37.3-1/178601. Every root criterion is satisfied and residual risks are recorded.
