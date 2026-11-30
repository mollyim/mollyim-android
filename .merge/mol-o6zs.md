---
id: mol-o6zs
status: closed
deps: []
links: []
created: 2026-11-29T00:58:17Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Resolve conversation and media UI conflicts

Resolve remaining fork-diverged UI conflicts: ConversationFragment.kt (payments strip + theme attributes + search-by-date e027ce4441 + giphy compose b21d1fb1b9), ConversationItem.java, ConversationItemFooter.java (theme attrs + presentTimer + footer measurement 6202ecd327), FromTextView.java (theme attrs), AttachmentManager.java (payments strip + giphy), MediaViewerActivity.kt (DynamicTheme vs legacy MediaPreview removal c2a3cda288 + media viewer transition 6f7b66f58b + LTR playback controls 9950c4c741), RecipientPicker.kt (theme attrs + hidden contacts), EditStoryNameFragment.kt, LocalTimeExtensions.kt (24-hour helper), linkpreview/LinkPreviewUtil.java (monero pattern + malformed markup guard 53df3044bc), feature/media-viewer test, sticker/emoji/animation commits touching fork-diverged layouts, and res/values arrays/colors/material_colors/strings conflicts (fork theme palette vs upstream new colors, app icon picker 2fdaa158c5 arrays, story/media strings). Fork theme-attribute migration must not regress: where upstream independently adopted ?attr styling prefer upstream, otherwise carry fork ThemeUtil usage.

## Acceptance Criteria

All listed conflicted files resolved; app builds and visual theme attributes are consistent (no @color/signal_* reintroduced where fork uses ?attr, unless upstream equivalent); monero link-preview pattern retained; LocalTimeExtensions 24-hour behavior retained; no payments references reintroduced in these files.


## Notes

**2026-11-29T09:53:34Z**

Delivered in 66e181fe60 and refined in 30227d6b2d: ConversationItem keeps payments stubs removed with upstream's deleted-message restructure; ConversationItemFooter keeps the static presentTimer; AttachmentManager keeps selectPayment removed; FromTextView/RecipientPicker/EditStoryName keep theme-attribute colors; LinkPreviewUtil keeps monero plus the markup guard; LocalTimeExtensions keeps the 24-hour helper; fork palette kept alongside upstream's archive colors and the new secondary-container tint; legacy MediaPreview deleted in favor of upstream's Compose viewer (MediaIntentFactory already targets it). :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:54Z**

Accepted. All listed conflicted files resolved; this session additionally removed the dead legacy MediaPreview/giphy search UI the parked merge left behind (exo_legacy_player_control_view, fragment_media_preview, giphy_activity, keyboard_pager_search_bar, KeyboardPageSearchView, its styleable, and the dead selectGif entry) and restored the signal_colorPrimary palette slot (light/night) pointing at molly_primary so upstream's archive background aliases resolve through Molly's palette — the only one of the 16 fork-dropped signal_* slots the merged tree references. updateColors ran clean with no diff, confirming no raw stock Signal hex reintroduced anywhere the fork palette maps; monero link-preview pattern, the markup guard, and the LocalTimeExtensions 24-hour helper retained; no payments references remain in these files (payments class-symbol scan vs fork-baseline is empty). Both release variants assemble and the full unit test suite passes.
