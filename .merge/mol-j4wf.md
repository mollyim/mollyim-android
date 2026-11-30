---
id: mol-j4wf
status: closed
deps: []
links: []
created: 2026-11-30T11:28:55Z
type: task
priority: 2
assignee: parent
parent: mol-ik39
---
# Deduplicate the app-side PlainTextKeyValueStore

Review of mol-rhzq found that app/src/main/java/org/thoughtcrime/securesms/keyvalue/PlainTextKeyValueStore.kt declares eight key constants and accessors that duplicate org.signal.storage.keyvalue.PlainTextKeyValueStore on the same encrypted preferences file, and that no production caller uses the app-side copies: SMS_MIGRATION_ID_OFFSET, DATABASE_ENCRYPTED_SECRET, DATABASE_UNENCRYPTED_SECRET, ATTACHMENT_ENCRYPTED_SECRET, ATTACHMENT_UNENCRYPTED_SECRET, APP_MIGRATION_VERSION, LAST_VERSION_CODE and LANGUAGE. Two classes are justified (lib code needs the store, the app must not be a dependency of lib/storage, the encryption policy stays in SecurePreferenceManager, the V1 full-backup export needs app protos, and a fork-owned file keeps upstream's rewritten lib file conflict-free). Two implementations and two inits are not: they leave two accessors per secret and force every entry point to initialise both stores.

## Design

Keep two classes, one implementation.

- The fork-owned app-side file keeps only what it owns: `THEME`, `DYNAMIC_COLORS_ENABLED`,
  `SYSTEM_EMOJI_PREFERRED`, `FIRST_INSTALL_VERSION`, the passphrase/biometric lock keys,
  `DIRECTORY_REFRESH_TIME`, `REFRESH_FCM_TOKEN_REQUIRED`, and `getPreferencesToSaveToBackup()`/Count().
- It reads and writes through `org.signal.storage.keyvalue.PlainTextKeyValueStore.legacyPreferences()`
  instead of holding its own `lateinit` copy of the preferences.
- `org.thoughtcrime.securesms.util.SecurePreferenceManager` keeps its plaintext-key filter and still
  references the app-side constants for `THEME` and `DYNAMIC_COLORS_ENABLED`.
- Upstream's `lib/storage` class is not edited. No secret changes reader or writer.

## Acceptance Criteria

- The app-side class declares none of the eight duplicated keys or accessors (`SMS_MIGRATION_ID_OFFSET`,
  `DATABASE_ENCRYPTED_SECRET`, `DATABASE_UNENCRYPTED_SECRET`, `ATTACHMENT_ENCRYPTED_SECRET`,
  `ATTACHMENT_UNENCRYPTED_SECRET`, `APP_MIGRATION_VERSION`, `LAST_VERSION_CODE`, `LANGUAGE`);
  every caller resolves them through `org.signal.storage.keyvalue.PlainTextKeyValueStore`.
- Production initialises the preferences once: `ApplicationContext.attachBaseContext` installs the
  lib store with `BuildConfig.VERSION_CODE` and `SecurePreferenceManager::getSecurePreferences`, and
  the app-side store either has no `init` or one that delegates (documented at the site).
- `app/src/test/java/org/thoughtcrime/securesms/testutil/PreferenceStores.kt` mirrors production
  after the change.
- `SecurePreferenceManager`'s plaintext-key list and the encryption behaviour are unchanged; DB and
  attachment secrets are still read and written through the lib provider path (`DatabaseSecretProvider`,
  `AppAttachmentSecretStore`).
- `getPreferencesToSaveToBackup()` returns the same records and count as before
  (`MollyPreferenceCompatibilityTest` unchanged and green).
- Checks pass: `:app:compileProdWebsiteDebugKotlin`,
  `:app:testProdWebsiteDebugUnitTest --tests 'org.thoughtcrime.securesms.keyvalue.*'`,
  `MissingDatabaseSecretTest`, and the full-backup/full-backup-importer tests.

## Notes

**2026-11-30T11:29:37Z**

Live-caller audit to scope the trim (grep over app/src/main and app/src/test, counting app-side accessor uses only):

- duplicated and dead app-side: smsMigrationIdOffset, databaseEncryptedSecret, databaseLegacyUnencryptedSecret, attachmentEncryptedSecret, attachmentLegacyUnencryptedSecret, appMigrationVersion, lastVersionCode, language. All real callers (DatabaseSecretProvider, AppAttachmentSecretStore, ApplicationMigrations, V168_SingleMessageTableMigration, VersionTracker, AppearanceSettingsRepository) already import org.signal.storage.keyvalue.PlainTextKeyValueStore, so these can be deleted rather than delegated.
- app-only and live, must stay: theme (8), isDynamicColorsEnabled (14), isSystemEmojiPreferred (4), passphraseLockEnabled (2), lockNotificationsEnabled (4), biometricScreenLockEnabled (2), FIRST_INSTALL_VERSION (read as a legacy key by MiscellaneousValues' migration), getPreferencesToSaveToBackup()/Count() (FullBackupExporter).
- app-only with no remaining caller, check before keeping: shouldRefreshFcmToken (0), directoryRefreshTime getter (0, while clearDirectoryRefreshTime() still has 1 caller).

Risk: the secrets path is the fail-closed protection against a missing database secret. Deleting the app-side accessors does not change who reads or writes the secret, but the MissingDatabaseSecretTest and MollyPreferenceCompatibilityTest must stay green to prove it.

**2026-11-30T13:52:22Z**

Delivered: the app-side class now contains only Molly-owned bootstrap/lock settings and V1 backup export, with every access delegating to lib/storage PlainTextKeyValueStore.legacyPreferences(). All eight duplicated constants/accessors and the app-side init are gone; ApplicationContext.attachBaseContext and PreferenceStores install only the lib store. Secret and language callers use the lib provider, while SecurePreferenceManager retains the same plaintext filter and shares the raw language key with V1 export. MollyPreferenceCompatibilityTest keeps the same behavior assertions, including four backup records. Checks pass: :app:compileProdWebsiteDebugKotlin, :app:testProdWebsiteDebugUnitTest --tests 'org.thoughtcrime.securesms.keyvalue.*', MissingDatabaseSecretTest, FullBackupExporterTest, and FullBackupImporterTest.

**2026-11-30T14:13:34Z**

Accepted from 196e44a95a. The app class has none of the eight duplicated keys/accessors or an initializer; production and PreferenceStores each install only the lib/storage store, and the app supplement resolves legacyPreferences() on every access. DatabaseSecretProvider/AppAttachmentSecretStore remain on the lib provider, the plaintext filter is behaviorally unchanged, and V1 export still emits the same three boolean records plus language. All required targeted checks pass, and the combined full :app:testProdWebsiteDebugUnitTest run is green: 5162 tests, 0 failures/errors (56 skipped).
