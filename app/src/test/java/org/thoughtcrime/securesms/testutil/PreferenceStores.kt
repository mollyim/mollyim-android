/*
 * Copyright 2026 Molly Instant Messenger
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.testutil

import android.content.Context
import org.thoughtcrime.securesms.BuildConfig
import org.thoughtcrime.securesms.util.SecurePreferenceManager

/**
 * MOLLY: installs the app's preference store exactly as [org.thoughtcrime.securesms.ApplicationContext]
 * does in attachBaseContext. Tests that construct a real SignalStore or read either preference view need
 * this before their first access; the production parity also means legacy shared-preferences migrations
 * read the same encrypted file under test.
 */
object PreferenceStores {

  @JvmStatic
  fun init(context: Context) {
    org.signal.storage.keyvalue.PlainTextKeyValueStore.init(
      context,
      BuildConfig.VERSION_CODE,
      SecurePreferenceManager::getSecurePreferences
    )
  }
}
