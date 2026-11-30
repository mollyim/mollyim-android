/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.help

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import im.molly.app.base.ApkInfo
import org.signal.appsettings.help.HelpSettingsAction
import org.signal.appsettings.help.HelpSettingsEvent
import org.signal.appsettings.help.HelpSettingsScreen
import org.signal.appsettings.help.HelpSettingsViewModel
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.core.ui.compose.CollectActions
import org.signal.core.util.Util
import org.thoughtcrime.securesms.R
import org.thoughtcrime.securesms.keyvalue.SignalStore
import org.thoughtcrime.securesms.util.CommunicationActions

/**
 * The help section, wired to its view model and to the links it opens.
 */
@Composable
fun HelpSettingsEntry(parentEventEmitter: (AppSettingsNavigationEvent) -> Unit) {
  val context = LocalContext.current
  val websiteUrl = stringResource(R.string.website_url)
  val supportCenterUrl = stringResource(R.string.support_center_url)
  val termsAndPrivacyPolicyUrl = stringResource(R.string.terms_and_privacy_policy_url)
  var showDisableLoggingDialog by remember { mutableStateOf(false) }

  // MOLLY: The version comes from the APK itself and the debug-logging toggle is Molly-owned state.
  val viewModel: HelpSettingsViewModel = viewModel {
    HelpSettingsViewModel(
      getLogEnabled = { SignalStore.molly.logEnabled },
      setLogEnabled = { SignalStore.molly.logEnabled = it },
      versionName = ApkInfo.versionName,
      parentEventEmitter = parentEventEmitter
    )
  }
  val state by viewModel.state.collectAsStateWithLifecycle()

  // MOLLY: Reload the logging choice when the screen becomes visible again.
  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  CollectActions(viewModel.actions) { action ->
    when (action) {
      HelpSettingsAction.OpenWebsite -> CommunicationActions.openBrowserLink(context, websiteUrl)
      HelpSettingsAction.OpenSupportCenter -> CommunicationActions.openBrowserLink(context, supportCenterUrl)
      is HelpSettingsAction.CopyVersionToClipboard -> Util.copyToClipboard(context, action.versionName)
      HelpSettingsAction.OpenTermsAndPrivacyPolicy -> CommunicationActions.openBrowserLink(context, termsAndPrivacyPolicyUrl)
      HelpSettingsAction.ConfirmDisableDebugLogging -> showDisableLoggingDialog = true
    }
  }

  HelpSettingsScreen(
    state = state,
    onEvent = viewModel::onEvent
  )

  if (showDisableLoggingDialog) {
    AlertDialog(
      onDismissRequest = { showDisableLoggingDialog = false },
      confirmButton = {
        TextButton(
          onClick = {
            showDisableLoggingDialog = false
            viewModel.onEvent(HelpSettingsEvent.DisableDebugLoggingConfirmed)
          }
        ) {
          Text(stringResource(android.R.string.ok))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDisableLoggingDialog = false }) {
          Text(stringResource(android.R.string.cancel))
        }
      },
      text = { Text(stringResource(R.string.HelpSettingsFragment_disable_and_delete_debug_log)) }
    )
  }
}
