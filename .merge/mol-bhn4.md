---
id: mol-bhn4
status: closed
deps: []
links: []
created: 2026-11-29T00:58:17Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Integrate calls changes with proxy routing and screen lock

Upstream changed calling: telecom beta (e8a6f2d81b), missed-call race fix on linked devices (8e818e52e5), call screen reopen guard (8c838f4008), glare handling (a8cd3e592e), RingRTC v2.74.0/v2.75.0 (0e0872cc15, b2859df63c), h265 remote config and internal toggle (9378c228a1, 9fcafc17a8), call-related strings. The fork routes WebRTC through the SOCKS proxy (WebRtcUtil.getProxyInfo -> Networking.getProxy), sets CallIntent.Action.NO_ACTION on notifications to clear pending screen-lock actions, and Molly has disappearing call history. Resolve service/webrtc and webrtc conflicts and ensure proxy routing still applies to RingRTC peer connections, call notifications still behave under passphrase lock, and Molly call-history disappearance is preserved.

## Acceptance Criteria

WebRtcUtil.getProxyInfo still feeds PeerConnection proxy config after RingRTC bumps; call notification actions remain compatible with screen lock; conflicted call files resolved; no direct-media path bypassing proxy is introduced.


## Notes

**2026-11-29T09:53:34Z**

Compiles after the merge, but call behavior has not been exercised: WebRtcUtil.getProxyInfo still feeds RingRTC proxy config, CallIntent keeps NO_ACTION for screen-lock clearing, and Molly call-history behavior is untouched. Next: review the auto-merged RingRTC/telecom changes against Molly's proxy and lock requirements.

**2026-11-29T13:37:22Z**

Verified against the auto-merged RingRTC 2.75.0/telecom changes: every webrtc ActionProcessor (incoming, outgoing, group, call-link pre-join) still passes WebRtcUtil.getProxyInfo() into the RingRTC peer connection options; getProxyInfo resolves through Networking.getProxy() with SOCKS mapped to PROXY_SOCKS5 and no direct fallback (null only when the user configured no proxy). CallNotificationBuilder keeps the MOLLY NO_ACTION action that clears pending actions held by the screen lock, and CallIntent keeps the NO_ACTION enum. The telecom beta files (CallParticipantsState, WebRtcAudioPicker31, CallControls, CallScreenController, ActiveCallManager, etc.) are audio-routing and UI plumbing with no network usage; call media still flows only through the proxied peer connections. The disappearing call-history mechanism is byte-identical to fork-baseline (CallTable expiring-calls region schedules missed-call deletion through ExpiringMessageManager; CallLogFragment/ContextMenu intact), and the call-quality survey job stays FailingJob-registered. :app:assembleProdWebsiteRelease passes.
