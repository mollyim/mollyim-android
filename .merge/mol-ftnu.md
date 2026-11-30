---
id: mol-ftnu
status: closed
deps: []
links: []
created: 2026-11-29T00:58:34Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Reconcile versioning, dependency bumps, and build variants

Merging v8.37.3 requires canonicalVersionName 8.37.3, canonicalVersionCode from upstream, mollyRevision reset to 1, currentHotfixVersion 0 in app/build.gradle.kts (auto-merged already; verify). Upstream also bumped libsignal (93c0ab9e27, daaae6be0e, c5ff562e2d), RingRTC (0e0872cc15, b2859df63c), media3 (bf2c2dece0), libphonenumber (ecd94cd184), added language split APK support with per-app language handling (93c8665f0c, 30c9c38279, 22c830df30) touching app/build.gradle.kts, settings.gradle.kts, libs.versions.toml, verification-metadata.xml (fork merge=union), and fork prebuilt-maven/pinned-deps setup (fork commits c6fcb6f82ae, 9085968ab48, e9fc29c1508, 47f67a2320, e8299a20b2c core-gms compat). Verify ./gradlew -q :app:printVersion reports 8.37.3-1; ensure language splits do not break prodWebsiteRelease/prodStoreRelease/stagingWebsiteRelease variants and reproducible-build metadata stays consistent; ensure dependency bumps land in the fork's pinned/verified dependency setup; core-gms compatibility check (Firebase Messaging) survives; the fork's updater (ApkUpdateValues/RemoteDeprecation via ApkInfo) stays correct.

## Acceptance Criteria

printVersion reports 8.37.3-1 with correct version code arithmetic; app prodWebsiteRelease and prodStoreRelease assemble (or at minimum configure) successfully with language splits handled for both store and website distributions; verification-metadata.xml passes dependency verification for bumped versions; core-gms check intact.


## Notes

**2026-11-29T09:53:34Z**

Partly delivered in 30227d6b2d: libsignal 0.108.0-1 and RingRTC 2.75.0-1 are recorded in verification-metadata with their real checksums; lib/locale uses core-gms stubs; language splits are off for APK distribution. Next: run ./gradlew -q :app:printVersion and confirm 8.37.3-1 plus the version-code arithmetic, then check the store/website variants.

**2026-11-29T13:41:54Z**

Accepted. ./gradlew -q :app:printVersion reports 8.37.3-1 with versionCode 178601 (1786*100+1+0, matching the fork versioning rule); :app:assembleProdWebsiteRelease and :app:assembleProdStoreRelease both complete fully, including R8 minification, resource shrinking, and dependency verification; libsignal 0.108.0-1 and RingRTC 2.75.0-1 are pinned with real checksums; language splits stay off for APK distribution (languageSplits=false, LANGUAGE_SPLITS buildConfig) with the split-install path stubbed through core-gms; checkGmsCompatibility passes ('core-gms supports the interfaces required by firebase-messaging:25.0.1'); the fork updater (ApkUpdateValues/RemoteDeprecation via ApkInfo) is intact; reproducible-build metadata untouched by the merge.
