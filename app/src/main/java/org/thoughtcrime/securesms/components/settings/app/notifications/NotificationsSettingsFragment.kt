package org.thoughtcrime.securesms.components.settings.app.notifications

import androidx.compose.runtime.Composable
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import org.signal.appsettings.routes.AppSettingsRoute
import org.signal.core.ui.compose.ComposeFragment
import org.thoughtcrime.securesms.R
import org.thoughtcrime.securesms.components.settings.app.appSettingsRouter
import org.thoughtcrime.securesms.util.navigation.safeNavigate

/** Fragment-graph fallback for the shared notification settings entry. */
class NotificationsSettingsFragment : ComposeFragment() {

  private val appSettingsRouter by appSettingsRouter(onNavigateToScreen = ::navigateToScreen)
  private val args: NotificationsSettingsFragmentArgs by navArgs()

  @Composable
  override fun FragmentContent() {
    NotificationsSettingsEntry(
      parentEventEmitter = appSettingsRouter::onEvent,
      playServicesErrorCode = args.playServicesErrorCode
    )
  }

  private fun navigateToScreen(route: AppSettingsRoute) {
    when (route) {
      AppSettingsRoute.NotificationsRoute.NotificationProfiles -> findNavController().safeNavigate(R.id.action_notificationsSettingsFragment_to_notificationProfilesFragment)
      AppSettingsRoute.NotificationsRoute.MutedNotifications -> findNavController().safeNavigate(R.id.action_notificationsSettingsFragment_to_mutedNotificationsFragment)
      AppSettingsRoute.NotificationsRoute.UnifiedPushSettings -> findNavController().safeNavigate(R.id.action_notificationsSettingsFragment_to_unifiedPushFragment)
      else -> error("Unexpected route: ${route.javaClass.name}")
    }
  }
}
