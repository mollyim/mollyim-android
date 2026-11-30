/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.privacy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import org.junit.Test
import org.signal.core.ui.SignalLayoutStressTest
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

class PrivacySettingsLayoutTest : SignalLayoutStressTest() {

  private val populated = PrivacySettingsState(
    blockedCount = 1234,
    showHiddenContacts = true,
    hiddenCount = 1234,
    readReceipts = true,
    typingIndicators = true,
    universalExpireTimer = 4.days,
    passphraseLock = true,
    passphraseLockTriggerValues = setOf("timeout"),
    passphraseLockTriggerOptions = listOf(PassphraseLockTriggerOption("timeout", "Timeout")),
    isPassphraseLockTimeoutEnabled = true,
    passphraseLockTimeout = 6.days + 23.hours,
    biometricScreenLock = true,
    screenSecurity = true,
    incognitoKeyboard = true
  )

  @Test
  fun `defaults`() = assertPassesLayoutChecks {
    Screen(PrivacySettingsState())
  }

  @Test
  fun `populated`() = assertPassesLayoutChecks {
    Screen(populated)
  }

  @Test
  fun `without a phone number`() = assertPassesLayoutChecks {
    Screen(populated.copy(hasPhoneNumber = false))
  }

  @Test
  fun `picking automatic lockdown`() = assertPassesLayoutChecks {
    Screen(populated.copy(dialog = PrivacySettingsState.Dialog.AutomaticLockdown))
  }

  @Test
  fun `showing a snackbar`() = assertPassesLayoutChecks {
    Screen(populated.copy(snackbar = PrivacySettingsState.Snackbar.BiometricsUnavailable))
  }

  @Composable
  private fun Screen(state: PrivacySettingsState) {
    // The biometrics helper needs a FragmentActivity to show its prompt. Inspection mode makes it pass straight through.
    CompositionLocalProvider(LocalInspectionMode provides true) {
      PrivacySettingsScreen(state = state, onEvent = {})
    }
  }
}
