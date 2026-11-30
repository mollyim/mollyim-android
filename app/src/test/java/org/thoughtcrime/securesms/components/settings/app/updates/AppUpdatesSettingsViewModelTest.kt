/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.updates

import android.app.Application
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.updates.AppUpdatesSettingsEvent
import org.signal.appsettings.updates.AppUpdatesSettingsState
import org.signal.storage.keyvalue.ApkUpdateValues
import org.thoughtcrime.securesms.apkupdate.ApkUpdateNotifications
import org.thoughtcrime.securesms.apkupdate.ApkUpdateRefreshListener
import org.thoughtcrime.securesms.dependencies.AppDependencies
import org.thoughtcrime.securesms.jobs.ApkUpdateJob
import org.thoughtcrime.securesms.keyvalue.MollyValues
import org.thoughtcrime.securesms.keyvalue.SignalStore
import org.thoughtcrime.securesms.testing.CoroutineDispatcherRule
import org.thoughtcrime.securesms.testutil.MockAppDependenciesRule
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, application = Application::class)
class AppUpdatesSettingsViewModelTest {

  companion object {
    private const val LAST_SUCCESSFUL_CHECK = 1_700_000_000_000L
  }

  private val testDispatcher = UnconfinedTestDispatcher()

  @get:Rule
  val dispatcherRule = CoroutineDispatcherRule(testDispatcher)

  private val navigationEvents = mutableListOf<AppSettingsNavigationEvent>()

  @get:Rule
  val appDependencies = MockAppDependenciesRule()

  private val apkUpdateValues = mockk<ApkUpdateValues>(relaxUnitFun = true)
  private val mollyValues = mockk<MollyValues>(relaxUnitFun = true)

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)

    mockkObject(SignalStore)
    mockkObject(ApkUpdateNotifications)
    mockkStatic(ApkUpdateRefreshListener::class)
    every { SignalStore.apkUpdate } returns apkUpdateValues
    every { SignalStore.molly } returns mollyValues
    every { apkUpdateValues.lastSuccessfulCheck } returns LAST_SUCCESSFUL_CHECK
    every { mollyValues.updateApkEnabled } returns false
    every { mollyValues.updateApkIncludeBetaEnabled } returns false
    every { ApkUpdateRefreshListener.scheduleIfAllowed(any()) } just Runs
    every { ApkUpdateNotifications.dismissInstallPrompt(any()) } just Runs
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
    unmockkAll()
  }

  @Test
  fun `initial state reflects storage`() = runTest(testDispatcher) {
    every { mollyValues.updateApkEnabled } returns true
    every { mollyValues.updateApkIncludeBetaEnabled } returns true

    val viewModel = createViewModel()

    assertThat(viewModel.state.value).isEqualTo(
      AppUpdatesSettingsState(
        lastCheckedTime = LAST_SUCCESSFUL_CHECK.milliseconds,
        autoUpdateEnabled = true,
        isAutoUpdateSupported = true,
        includeBetaEnabled = true,
        versionName = "test-version"
      )
    )
  }

  @Test
  fun `initial state reports a device that cannot auto update`() = runTest(testDispatcher) {
    val viewModel = createViewModel(isAutoUpdateSupported = false)

    assertThat(viewModel.state.value.isAutoUpdateSupported).isFalse()
  }

  @Test
  fun `initial state reports never having checked`() = runTest(testDispatcher) {
    every { apkUpdateValues.lastSuccessfulCheck } returns 0L

    val viewModel = createViewModel()

    assertThat(viewModel.state.value.lastCheckedTime).isEqualTo(Duration.ZERO)
  }

  @Test
  fun `ScreenResumed picks up a check that finished while the screen was away`() = runTest(testDispatcher) {
    val viewModel = createViewModel()
    every { apkUpdateValues.lastSuccessfulCheck } returns LAST_SUCCESSFUL_CHECK + 1000

    viewModel.onEvent(AppUpdatesSettingsEvent.ScreenResumed)

    assertThat(viewModel.state.value.lastCheckedTime).isEqualTo((LAST_SUCCESSFUL_CHECK + 1000).milliseconds)
  }

  @Test
  fun `AutoUpdateToggled on saves and shows the new value`() = runTest(testDispatcher) {
    val viewModel = createViewModel()
    every { mollyValues.updateApkEnabled = true } answers { every { mollyValues.updateApkEnabled } returns true }

    viewModel.onEvent(AppUpdatesSettingsEvent.AutoUpdateToggled(true))

    verify { mollyValues.updateApkEnabled = true }
    verify { ApkUpdateRefreshListener.scheduleIfAllowed(any()) }
    verify { AppDependencies.jobManager.add(ofType<ApkUpdateJob>()) }
    assertThat(viewModel.state.value.autoUpdateEnabled).isTrue()
  }

  @Test
  fun `AutoUpdateToggled off saves and shows the new value`() = runTest(testDispatcher) {
    every { mollyValues.updateApkEnabled } returns true
    val viewModel = createViewModel()
    every { mollyValues.updateApkEnabled = false } answers { every { mollyValues.updateApkEnabled } returns false }

    viewModel.onEvent(AppUpdatesSettingsEvent.AutoUpdateToggled(false))

    verify { mollyValues.updateApkEnabled = false }
    assertThat(viewModel.state.value.autoUpdateEnabled).isFalse()
  }

  @Test
  fun `IncludeBetaToggled saves the channel and refreshes updates`() = runTest(testDispatcher) {
    val viewModel = createViewModel()
    every { mollyValues.updateApkIncludeBetaEnabled = true } answers { every { mollyValues.updateApkIncludeBetaEnabled } returns true }

    viewModel.onEvent(AppUpdatesSettingsEvent.IncludeBetaToggled(true))

    verify { mollyValues.updateApkIncludeBetaEnabled = true }
    verify { ApkUpdateNotifications.dismissInstallPrompt(any()) }
    verify { AppDependencies.jobManager.add(ofType<ApkUpdateJob>()) }
    assertThat(viewModel.state.value.includeBetaEnabled).isTrue()
  }

  @Test
  fun `CheckForUpdatesClicked enqueues an update check`() = runTest(testDispatcher) {
    val viewModel = createViewModel()

    viewModel.onEvent(AppUpdatesSettingsEvent.CheckForUpdatesClicked)

    verify(exactly = 1) { AppDependencies.jobManager.add(ofType<ApkUpdateJob>()) }
    assertThat(navigationEvents).isEmpty()
  }

  @Test
  fun `NavigateBackClicked navigates back`() = runTest(testDispatcher) {
    val viewModel = createViewModel()

    viewModel.onEvent(AppUpdatesSettingsEvent.NavigateBackClicked)

    assertThat(navigationEvents).containsExactly(AppSettingsNavigationEvent.NavigateBack())
  }

  private fun createViewModel(isAutoUpdateSupported: Boolean = true): AppUpdatesSettingsViewModel {
    return AppUpdatesSettingsViewModel(
      parentEventEmitter = { navigationEvents += it },
      isAutoUpdateSupported = isAutoUpdateSupported,
      versionName = "test-version"
    )
  }
}
