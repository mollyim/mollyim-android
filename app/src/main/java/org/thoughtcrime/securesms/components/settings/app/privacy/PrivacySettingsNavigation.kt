/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.privacy

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.routes.AppSettingsRoute
import org.signal.core.ui.compose.split.detailEntry
import org.thoughtcrime.securesms.components.settings.app.privacy.advanced.AdvancedPrivacySettingsEntry
import org.thoughtcrime.securesms.components.settings.app.privacy.expire.ExpireTimerSettingsEntry
import org.thoughtcrime.securesms.components.settings.app.privacy.expire.ExpireTimerSettingsViewModel
import org.thoughtcrime.securesms.components.settings.app.privacy.hidden.HiddenContactsEntry
import org.thoughtcrime.securesms.components.settings.app.privacy.pnp.PhoneNumberPrivacySettingsEntry

/**
 * Registers the routes within the privacy section of app settings.
 */
fun EntryProviderScope<NavKey>.registerPrivacyRoutes(parentEventEmitter: (AppSettingsNavigationEvent) -> Unit) {
  detailEntry<AppSettingsRoute.PrivacyRoute.Privacy> {
    PrivacySettingsEntry(parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.PrivacyRoute.PhoneNumberPrivacy> {
    PhoneNumberPrivacySettingsEntry(parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.PrivacyRoute.HiddenContacts> {
    HiddenContactsEntry(parentEventEmitter = parentEventEmitter)
  }

  // MOLLY: the upstream screen-lock settings screen is removed; the privacy screen carries
  // Molly's passphrase-lock rows directly.

  detailEntry<AppSettingsRoute.PrivacyRoute.Advanced> {
    AdvancedPrivacySettingsEntry(parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.PrivacyRoute.ExpiringMessages> {
    ExpireTimerSettingsEntry(config = ExpireTimerSettingsViewModel.Config(), parentEventEmitter = parentEventEmitter)
  }
}
