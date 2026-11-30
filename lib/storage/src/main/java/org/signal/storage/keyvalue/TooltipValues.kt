package org.signal.storage.keyvalue

import android.content.Context

// MOLLY: The sticker-intro and swipe-to-reply tooltips and their legacy shared-prefs migration were removed;
// no Molly UI presents them.
class TooltipValues(store: KeyValueStore, @Suppress("UNUSED_PARAMETER") context: Context) : SignalStoreValues(store) {

  companion object {
    private const val GROUP_CALLING_MAX_TOOLTIP_DISPLAY_COUNT = 3

    private const val BLUR_HUD_ICON = "tooltip.blur_hud_icon"
    private const val GROUP_CALL_SPEAKER_VIEW = "tooltip.group_call_speaker_view"
    private const val GROUP_CALL_TOOLTIP_DISPLAY_COUNT = "tooltip.group_call_tooltip_display_count"
    private const val MULTI_FORWARD_DIALOG = "tooltip.multi.forward.dialog"
    private const val BUBBLE_OPT_OUT = "tooltip.bubble.opt.out"
    private const val PROFILE_SETTINGS_QR_CODE = "tooltip.profile_settings_qr_code"
    private const val CALLING_SWITCH_CAMERA = "tooltip.calling.switch_camera"
  }

  public override fun onFirstEverAppLaunch() {
    markMultiForwardDialogSeen()
  }

  override val keysToIncludeInBackup: List<String>
    get() = emptyList()

  fun hasSeenBlurHudIconTooltip(): Boolean {
    return getBoolean(BLUR_HUD_ICON, false)
  }

  fun markBlurHudIconTooltipSeen() {
    putBoolean(BLUR_HUD_ICON, true)
  }

  fun hasSeenGroupCallSpeakerView(): Boolean {
    return getBoolean(GROUP_CALL_SPEAKER_VIEW, false)
  }

  fun markGroupCallSpeakerViewSeen() {
    putBoolean(GROUP_CALL_SPEAKER_VIEW, true)
  }

  fun shouldShowGroupCallingTooltip(): Boolean {
    return getInteger(GROUP_CALL_TOOLTIP_DISPLAY_COUNT, 0) < GROUP_CALLING_MAX_TOOLTIP_DISPLAY_COUNT
  }

  fun markGroupCallingTooltipSeen() {
    putInteger(GROUP_CALL_TOOLTIP_DISPLAY_COUNT, getInteger(GROUP_CALL_TOOLTIP_DISPLAY_COUNT, 0) + 1)
  }

  fun markGroupCallingLobbyEntered() {
    putInteger(GROUP_CALL_TOOLTIP_DISPLAY_COUNT, Int.MAX_VALUE)
  }

  fun showMultiForwardDialog(): Boolean {
    return getBoolean(MULTI_FORWARD_DIALOG, true)
  }

  fun markMultiForwardDialogSeen() {
    putBoolean(MULTI_FORWARD_DIALOG, false)
  }

  fun hasSeenBubbleOptOutTooltip(): Boolean {
    return getBoolean(BUBBLE_OPT_OUT, false)
  }

  fun markBubbleOptOutTooltipSeen() {
    putBoolean(BUBBLE_OPT_OUT, true)
  }

  fun showProfileSettingsQrCodeTooltop(): Boolean {
    return getBoolean(PROFILE_SETTINGS_QR_CODE, true)
  }

  fun markProfileSettingsQrCodeTooltipSeen() {
    putBoolean(PROFILE_SETTINGS_QR_CODE, false)
  }

  fun showCallingSwitchCameraTooltip(): Boolean {
    return getBoolean(CALLING_SWITCH_CAMERA, true)
  }

  fun markCallingSwitchCameraTooltipSeen() {
    putBoolean(CALLING_SWITCH_CAMERA, false)
  }
}
