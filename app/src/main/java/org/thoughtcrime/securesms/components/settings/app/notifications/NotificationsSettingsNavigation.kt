/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.notifications

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import im.molly.unifiedpush.components.settings.app.notifications.UnifiedPushSettingsFragment
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.routes.AppSettingsRoute
import org.signal.core.ui.compose.Fragments
import org.signal.core.ui.compose.split.detailEntry
import org.thoughtcrime.securesms.components.settings.app.notifications.muted.MutedNotificationsEntry
import org.thoughtcrime.securesms.components.settings.app.notifications.profiles.allowedmembers.AddAllowedMembersEntry
import org.thoughtcrime.securesms.components.settings.app.notifications.profiles.created.NotificationProfileCreatedEntry
import org.thoughtcrime.securesms.components.settings.app.notifications.profiles.details.NotificationProfileDetailsEntry
import org.thoughtcrime.securesms.components.settings.app.notifications.profiles.edit.EditNotificationProfileEntry
import org.thoughtcrime.securesms.components.settings.app.notifications.profiles.list.NotificationProfilesEntry
import org.thoughtcrime.securesms.components.settings.app.notifications.profiles.schedule.EditNotificationProfileScheduleEntry
import org.thoughtcrime.securesms.components.settings.app.notifications.profiles.selectrecipients.SelectRecipientsEntry

/**
 * Registers the routes within the notifications section of app settings.
 */
fun EntryProviderScope<NavKey>.registerNotificationsRoutes(parentEventEmitter: (AppSettingsNavigationEvent) -> Unit) {
  detailEntry<AppSettingsRoute.NotificationsRoute.Notifications> {
    NotificationsSettingsEntry(parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.PlayServicesProblem> { route ->
    NotificationsSettingsEntry(parentEventEmitter = parentEventEmitter, playServicesErrorCode = route.errorCode)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.UnifiedPushSettings> {
    Fragments.Fragment<UnifiedPushSettingsFragment>(modifier = Modifier.fillMaxSize())
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.MutedNotifications> {
    MutedNotificationsEntry(recipientId = null, parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.NotificationProfiles> {
    NotificationProfilesEntry(parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.ProfileDetails> { route ->
    NotificationProfileDetailsEntry(profileId = route.profileId, parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.EditProfile> { route ->
    EditNotificationProfileEntry(profileId = route.profileId, parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.AddAllowedMembers> { route ->
    AddAllowedMembersEntry(profileId = route.profileId, parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.SelectRecipients> { route ->
    SelectRecipientsEntry(profileId = route.profileId, currentMembers = route.currentSelection.toSet(), parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.EditSchedule> { route ->
    EditNotificationProfileScheduleEntry(profileId = route.profileId, createMode = route.createMode, parentEventEmitter = parentEventEmitter)
  }

  detailEntry<AppSettingsRoute.NotificationsRoute.Created> { route ->
    NotificationProfileCreatedEntry(profileId = route.profileId, parentEventEmitter = parentEventEmitter)
  }
}
