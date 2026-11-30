/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.locale

import org.signal.core.util.ByteSize

// The installer error codes the app already knows how to explain. Molly never reaches them because it
// ships every language, but the UI and its tests still speak this vocabulary.
private const val PLAY_STORE_NOT_FOUND = -14
private const val API_NOT_AVAILABLE = -5
private const val APP_NOT_OWNED = -15
private const val INSUFFICIENT_STORAGE = -10

sealed interface LanguageInstallStatus {
  /** [totalBytes] is the size of the download, or 0 while Play hasn't reported it. */
  data class Downloading(val totalBytes: ByteSize) : LanguageInstallStatus

  data class NeedsPlayConfirmation(val sessionId: Int) : LanguageInstallStatus

  data object Installed : LanguageInstallStatus

  data object Cancelled : LanguageInstallStatus

  data class Failed(val playErrorCode: Int) : LanguageInstallStatus {
    /** Play will never serve this install, so asking again cannot help. */
    val isPermanent: Boolean
      get() = playErrorCode == PLAY_STORE_NOT_FOUND ||
        playErrorCode == API_NOT_AVAILABLE ||
        playErrorCode == APP_NOT_OWNED

    val isStorageFull: Boolean
      get() = playErrorCode == INSUFFICIENT_STORAGE
  }
}
