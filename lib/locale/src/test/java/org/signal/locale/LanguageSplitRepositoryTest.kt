/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.locale

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.test.core.app.ApplicationProvider
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, application = Application::class)
class LanguageSplitRepositoryTest {

  private val context: Context = ApplicationProvider.getApplicationContext()

  @After
  fun tearDown() {
    AppLocale.reset()
  }

  @Test
  fun `a universal APK has every language`() {
    val languages = LanguageSplitRepository.readInstalledLanguages(ApplicationInfo(), languageSplits = true)

    assertThat(languages.isSplitInstall).isFalse()
    assertThat(languages.contains(Locale.GERMAN)).isTrue()
  }

  @Test
  fun `a bundle built without language splits is universal`() {
    val languages = LanguageSplitRepository.readInstalledLanguages(
      ApplicationInfo().apply {
        splitSourceDirs = arrayOf(
          "/data/app/pkg/split_config.arm64_v8a.apk",
          "/data/app/pkg/split_config.xxhdpi.apk"
        )
      },
      languageSplits = false
    )

    assertThat(languages.isSplitInstall).isFalse()
    assertThat(languages.contains(Locale.FRENCH)).isTrue()
  }

  @Test
  fun `a split install only has the attached language splits`() {
    val languages = LanguageSplitRepository.readInstalledLanguages(
      ApplicationInfo().apply {
        splitSourceDirs = arrayOf(
          "/data/app/pkg/split_config.arm64_v8a.apk",
          "/data/app/pkg/split_config.xxhdpi.apk",
          "/data/app/pkg/split_config.en.apk",
          "/data/app/pkg/split_config.de.apk"
        )
      },
      languageSplits = true
    )

    assertThat(languages).isEqualTo(InstalledLanguages(setOf("en", "de")))
  }

  @Test
  fun `the repository always reports every language as installed`() = runTest {
    val repository = LanguageSplitRepository(context, languageSplits = false)

    assertThat(repository.availability("de")).isEqualTo(LanguageAvailability.Installed)
    assertThat(repository.install("de").toList()).containsExactly(LanguageInstallStatus.Installed)
    assertThat(repository.pendingRestartLanguage.value).isNull()

    repository.installMissingLanguagesIfNecessary("de")

    assertThat(repository.pendingRestartLanguage.value).isNull()
  }
}
