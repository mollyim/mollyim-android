/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.locale

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import java.io.File

/**
 * Keeps the language-picker API used by the app while Molly ships every translation in the APK.
 * No language is ever delivered as a Play feature-delivery split, so every language is already installed.
 */
class LanguageSplitRepository @JvmOverloads constructor(
  @Suppress("UNUSED_PARAMETER") context: Context,
  @Suppress("UNUSED_PARAMETER") languageSplits: Boolean
) {

  companion object {
    private val LANGUAGE_SPLIT = Regex("[a-z]{2,3}")

    /**
     * [languageSplits] is the build's flag: a bundle built without language splits still ships ABI and density splits,
     * and a Play install whose device language has no split looks the same on disk.
     */
    internal fun readInstalledLanguages(applicationInfo: ApplicationInfo, languageSplits: Boolean): InstalledLanguages {
      val splitSourceDirs = applicationInfo.splitSourceDirs.orEmpty()
      if (!languageSplits || splitSourceDirs.isEmpty()) {
        return InstalledLanguages(splitLanguageCodes = null)
      }

      val languages = splitSourceDirs
        .asSequence()
        .map { File(it).name.removePrefix("split_").removeSuffix(".apk") }
        .filter { it.startsWith("config.") }
        .map { it.removePrefix("config.") }
        .filter { LANGUAGE_SPLIT.matches(it) }
        .toSet()

      return InstalledLanguages(languages)
    }
  }

  private val _pendingRestartLanguage = MutableStateFlow<String?>(null)

  /** Never set: every language is already on disk, so there is nothing to wait for a restart for. */
  val pendingRestartLanguage: StateFlow<String?> = _pendingRestartLanguage.asStateFlow()

  fun availability(@Suppress("UNUSED_PARAMETER") language: String): LanguageAvailability = LanguageAvailability.Installed

  fun install(@Suppress("UNUSED_PARAMETER") language: String): Flow<LanguageInstallStatus> = flowOf(LanguageInstallStatus.Installed)

  fun confirm(@Suppress("UNUSED_PARAMETER") sessionId: Int, @Suppress("UNUSED_PARAMETER") launcher: ActivityResultLauncher<IntentSenderRequest>) = Unit

  fun installMissingLanguagesIfNecessary(@Suppress("UNUSED_PARAMETER") language: String) = Unit

  fun dismissPendingRestart() {
    _pendingRestartLanguage.value = null
  }
}
