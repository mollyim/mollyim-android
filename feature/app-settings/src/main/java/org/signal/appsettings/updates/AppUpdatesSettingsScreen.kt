/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.updates

import android.text.format.DateUtils
import androidx.annotation.VisibleForTesting
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.lifecycle.compose.LifecycleResumeEffect
import org.signal.appsettings.AppSettingsLazyColumn
import org.signal.appsettings.R
import org.signal.core.ui.compose.DayNightPreviews
import org.signal.core.ui.compose.Rows
import org.signal.core.ui.compose.Scaffolds
import org.signal.core.ui.compose.SignalIcons
import org.signal.core.ui.compose.SignalPreviewWrapper
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@VisibleForTesting
object AppUpdatesSettingsTestTags {
  const val SCROLLER = "scroller"
  const val ROW_AUTO_UPDATE = "row-auto-update"
  const val ROW_INCLUDE_BETA = "row-include-beta"
  const val ROW_CHECK_FOR_UPDATES = "row-check-for-updates"
  const val ROW_VERSION = "row-version"
}

/**
 * Settings around app updates. Builds without Molly's updater are directed to their app store instead.
 */
@Composable
fun AppUpdatesSettingsScreen(
  state: AppUpdatesSettingsState,
  onEvent: (AppUpdatesSettingsEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  LifecycleResumeEffect(Unit) {
    onEvent(AppUpdatesSettingsEvent.ScreenResumed)
    onPauseOrDispose {}
  }

  Scaffolds.Settings(
    title = stringResource(R.string.preferences_app_updates__title),
    onNavigationClick = { onEvent(AppUpdatesSettingsEvent.NavigateBackClicked) },
    navigationIcon = SignalIcons.ArrowStart.imageVector,
    modifier = modifier,
    expandableTitle = true
  ) { paddingValues ->
    AppSettingsLazyColumn(
      scaffoldPadding = paddingValues,
      modifier = Modifier.testTag(AppUpdatesSettingsTestTags.SCROLLER)
    ) {
      if (!state.isAutoUpdateSupported) {
        item {
          Rows.TextRow(
            text = {
              Text(
                text = stringResource(R.string.HelpSettingsFragment_for_updates_please_check_your_app_store),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          )
        }
      }

      item {
        Rows.TextRow(
          text = stringResource(R.string.HelpSettingsFragment__version),
          label = state.versionName,
          modifier = Modifier.testTag(AppUpdatesSettingsTestTags.ROW_VERSION)
        )
      }

      if (state.isAutoUpdateSupported) {
        item {
          Rows.ToggleRow(
            checked = state.autoUpdateEnabled,
            text = stringResource(R.string.preferences__autoupdate_molly),
            label = stringResource(R.string.preferences__periodically_check_for_new_releases_and_ask_to_install_them),
            onCheckChanged = { onEvent(AppUpdatesSettingsEvent.AutoUpdateToggled(it)) },
            modifier = Modifier.testTag(AppUpdatesSettingsTestTags.ROW_AUTO_UPDATE)
          )
        }

        item {
          Rows.ToggleRow(
            checked = state.includeBetaEnabled,
            text = stringResource(R.string.preferences__include_beta_updates),
            label = stringResource(R.string.preferences__beta_versions_are_intended_for_testing_purposes_and_may_contain_bugs),
            onCheckChanged = { onEvent(AppUpdatesSettingsEvent.IncludeBetaToggled(it)) },
            modifier = Modifier.testTag(AppUpdatesSettingsTestTags.ROW_INCLUDE_BETA)
          )
        }

        item {
          val checkTime = rememberLastSuccessfulUpdateStrings(state.lastCheckedTime)
          val label = stringResource(
            R.string.AppUpdatesSettingsFragment__last_checked_s,
            checkTime?.first ?: stringResource(R.string.preferences__never)
          )
          val contentDescription = checkTime?.second?.let {
            stringResource(R.string.AppUpdatesSettingsFragment__last_checked_s, it)
          }
          Rows.TextRow(
            text = stringResource(R.string.EnableAppUpdatesMegaphone_check_for_updates),
            label = label,
            enabled = state.autoUpdateEnabled,
            onClick = { onEvent(AppUpdatesSettingsEvent.CheckForUpdatesClicked) },
            modifier = Modifier
              .testTag(AppUpdatesSettingsTestTags.ROW_CHECK_FOR_UPDATES)
              .semantics { contentDescription?.let { this.contentDescription = it } }
          )
        }
      }
    }
  }
}

@Composable
private fun rememberLastSuccessfulUpdateStrings(lastUpdateTime: Duration): Pair<String, String>? {
  return remember(lastUpdateTime) {
    if (lastUpdateTime > Duration.ZERO) {
      val timestamp = lastUpdateTime.inWholeMilliseconds
      val relative = DateUtils.getRelativeTimeSpanString(timestamp, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
      val absolute = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault()).format(Date(timestamp))
      relative to absolute
    } else {
      null
    }
  }
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun AppUpdatesSettingsScreenPreview() {
  AppUpdatesSettingsScreen(
    state = AppUpdatesSettingsState(
      lastCheckedTime = System.currentTimeMillis().milliseconds,
      autoUpdateEnabled = true,
      isAutoUpdateSupported = true,
      includeBetaEnabled = true,
      versionName = "1.2.3-1"
    ),
    onEvent = {}
  )
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun AppUpdatesSettingsScreenNeverCheckedPreview() {
  AppUpdatesSettingsScreen(
    state = AppUpdatesSettingsState(versionName = "1.2.3-1"),
    onEvent = {}
  )
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun AppUpdatesSettingsScreenStoreBuildPreview() {
  AppUpdatesSettingsScreen(
    state = AppUpdatesSettingsState(versionName = "1.2.3-1"),
    onEvent = {}
  )
}
