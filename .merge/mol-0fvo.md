---
id: mol-0fvo
status: closed
deps: []
links: []
created: 2026-11-29T00:51:05Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
tags: [analysis]
---
# Analyze upstream history

Analyze every fixed upstream commit oldest-to-newest and record its Molly consequences in the Ticket graph.

## Analysis Cursor

last-complete: 2dd57038758b

## Acceptance Criteria

- The cursor reaches upstream-target after every commit in the fixed history is processed.
- Every identified work item has an owning Task with an expected result and minimal acceptance criteria.
- Required selective no-edit rationale is recorded.
- Invalidated or revised Tasks are corrected, rejected, split, or replaced.
- All resume state and evidence are committed on the carrier.


## Notes

**2026-11-29T01:05:06Z**

Completed initial traversal of all 251 commits in 515db93fb482..2dd57038758b (v8.34.2 -> v8.37.3). The range spans upstream releases 8.35.0-8.37.3: a large app-settings migration to events-driven/Nav3 architecture, keyvalue/RemoteConfig/locale extraction into lib modules (lib/storage, lib/remote-config, lib/locale), network-stack migration to libsignal-net (PreKey, keepalive removal, RequestResult), non-FCM background-connection toggle, telecom beta for calls, language split APK support, screen-security remote automation, hidden-contact pre-release, and continued payments/donations evolution.

Theme-owned work (rationale and commit addresses live in the owning Tasks):
- mol-vatv network/proxy stack; mol-rhzq keyvalue/lib-storage; mol-rbee remote-config; mol-sqte settings migration; mol-i4hc passphrase/app-shell; mol-rtfi manifest; mol-b8pe payments strip; mol-bhn4 calls; mol-o6zs conversation/media UI; mol-4gi4 debug logging; mol-xad3 hidden contacts; mol-c81w registration/linked devices; mol-ftnu versioning/deps/build variants; mol-5r3x screen security; mol-r3sk translations; mol-sy4i gitattributes.

Selective no-edit rationale (verified against fork-baseline d0f41c7e54fb and carrier tree):
1. SignalDatabaseMigrations.kt auto-merge is sound: upstream's reuse of versions 238/268 collides with Molly extraMigrations by design (the fork's merge-by-version map appends signalMigrations-first, both run); upstream's 190 to V190_UniqueMessageMigration stays replaced by Molly's V190_UpdatePendingSelfDataMigration per established fork choice; new upstream migrations through V333_AddMediaOverviewIndexes appended. Verification only.
2. ApplicationMigrations.java auto-merge retained fork's skipped legacy migrations and KBS_MIGRATION_FIX; upstream's new MEDIA_OVERVIEW_INDEXES=178 introduces no version clash. No passphrase-path bypass introduced; verification only (tracked in mol-i4hc).
3. Backups.proto -> BackupsLegacy.proto rename (7a327c9a91) preserved the fork's integerValue=41 field used by keyvalue backup serialization. No edit needed.
4. FcmReceiveService is unchanged in the range, so UnifiedPushReceiver's FcmReceiveService.handleReceivedNotification entry point stays valid (FcmFetchManager fork rework auto-merged; tracked in mol-vatv).
5. The 11 version-bump commits auto-merged app/build.gradle.kts to canonicalVersionName 8.37.3 / canonicalVersionCode 1786 with mollyRevision=1 and currentHotfixVersion=0, matching the fork versioning rule; printVersion verification owned by mol-ftnu.
6. The 10 translation/static commits are mechanical: values-*/strings.xml came via the merge=theirs driver, app/static-ips.properties is upstream-owned and merged normally; regeneration is owned by mol-r3sk. Baseline-profile updates are generated artifacts taken from upstream.
7. The 67 commits with no intersection with fork-diverged code, conflicts, or invariant paths are routine: their files are identical at fork-baseline, so auto-merge yields upstream content by construction; fork-owned callers are protected by the build/test acceptance of the theme tasks.
8. Screen-security automation interaction with Molly is decided as accept-upstream (aligned with Molly's hardening stance; fork keeps the user screen-security preference) with lock-flow verification; rationale and acceptance in mol-5r3x.
9. Hidden contacts (a61f546bea, 714c361b4d) is an upstream remote-config-gated pre-release feature; Molly's block-unknown-contacts semantics are unaffected in principle and verified in mol-xad3.

Risks: (a) silent auto-merges on invariant files (Job.java gating is conflicted not silent, but FcmFetchManager, notifications/v2 KeyCachingService.isLocked() call sites, and libsignal-service local patches auto-merged) - each is explicitly re-verified in its owning task; (b) the parked merge resurrected no fork-deleted payments files except where the fork itself kept neutered stubs (PaymentsValues, ManageDonationsFragment, CreditCardFragment) - owned by mol-b8pe; (c) .gitattributes lost upstream rules before this session - owned by mol-sy4i.

**2026-11-29T01:05:15Z**

Acceptance: (1) cursor at upstream-target 2dd57038758b after processing all 251 commits (checkpoint e644914e4a); (2) all identified work items are owned by tasks mol-vatv, mol-rhzq, mol-rbee, mol-sqte, mol-i4hc, mol-rtfi, mol-b8pe, mol-bhn4, mol-o6zs, mol-4gi4, mol-xad3, mol-c81w, mol-ftnu, mol-5r3x, mol-r3sk, mol-sy4i, each with expected result and minimal acceptance criteria; (3) selective no-edit rationale recorded for auto-merged invariant files and routine classes; (4) task corrections from later commits applied (mol-b8pe PaymentsValues stub, mol-i4hc job gating and migration verification, mol-vatv FcmFetchManager and libsignal-service patches, mol-rbee dependency-injection mechanism); (5) all resume state committed on the carrier in e644914e4a.
