---
id: mol-vatv
status: closed
deps: []
links: []
created: 2026-11-29T00:57:48Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Integrate network stack changes behind Molly proxy routing

Upstream v8.34.2..v8.37.3 changed the network stack: PreKey operations migrated to libsignal-net (4af8108670), RemoteConfigApi moved to RequestResult (92b267fb16), SealedSenderAccess moved to core/network (1d592c7b85), manual WebSocket keepalives removed (37f8b149dd), non-FCM users can disable the background connection (c3ddf9a26d), and libsignal bumped to v0.106.1/v0.107.0/v0.108.0 (93c0ab9e27, daaae6be0e, c5ff562e2d). The fork routes all traffic through NetworkManager/SocksProxy (app/src/main/java/org/thoughtcrime/securesms/net/) and carries local libsignal-service patches (PushServiceSocket per-domain trust via BlacklistingTrustManager X509ExtendedTrustManager from fork commit d0f41c7e54f, OkHttpWebSocketConnection, StaticCredentialsProvider, MissingCapabilitiesException). Resolve the conflicted SignalServiceNetworkAccess.kt, SignalProxyUtil.kt, IncomingMessageObserver.kt, RefreshAttributesJob, AppDependencies/NetworkDependenciesModule wiring so every network path (messages, PreKey, remote config fetch, calls, link previews, backups) still resolves through Networking.proxy/ProxyConfig with no silent direct-connection fallback, and wire the non-FCM background-connection toggle so Molly no-Google users keep working WebSocket delivery (and UnifiedPush remains an alternative).

## Acceptance Criteria

All conflicted network-path files are resolved with Molly proxy resolution intact; grep shows no new network client constructed outside NetworkManager-provided factories (review AppDependencies, NetworkDependenciesModule, dependencies/, net/); IncomingMessageObserver keeps fork proxyConfig resolution; testWebsocketConnectionUnregistered in SignalProxyUtil survives; no direct fallback added.


## Notes

**2026-11-29T01:04:33Z**

Additions from analysis: FcmFetchManager.kt is fork-diverged (lastPushNs fetch/shutdown rework, public postMayHaveMessagesNotification) and auto-merged with upstream's 1-line change - verify Molly's no-FCM fetch behavior intact. FcmReceiveService.handleReceivedNotification (the UnifiedPushReceiver entry point) is unchanged in the upstream range. libsignal-service local patches to reconcile with upstream changes: PushServiceSocket (93 lines fork delta incl. per-domain trust), OkHttpWebSocketConnection (26 lines, interacts with 37f8b149dd keepalive removal), StaticCredentialsProvider, MissingCapabilitiesException, AccountApi.kt (c5ff562e2d).

**2026-11-29T09:53:34Z**

Delivered in 99305ab857 and refined in 30227d6b2d: SignalServiceNetworkAccess keeps Networking.proxySelectorForSocks; SignalProxyUtil stays the fork's websocket probe; IncomingMessageObserver keeps the fork websocket conditions and NetworkManager proxy reporting; core/network regains SignalProxy routing user proxies through SOCKS with remote DNS (no local resolver leak); lib/locale takes core-gms stubs and language splits are off for APK distribution; FcmFetchManager/notifications' isLocked call sites compile. :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:36Z**

Accepted. Every network client resolves through the NetworkManager-provided factories: AppDependencies.okHttpClient/signalOkHttpClient come from NetworkDependenciesModule's provider, and S3, the Giphy MP4 repository, and the glide loaders all derive from them via newBuilder() — no client constructed outside the fork stack. WebRtcUtil.getProxyInfo still resolves through Networking.getProxy() with SOCKS mapped to RingRTC PROXY_SOCKS5 and no direct fallback. IncomingMessageObserver keeps the fork websocket conditions and NetworkManager proxy reporting, SignalProxyUtil keeps the websocket probe and testWebsocketConnectionUnregistered, FcmReceiveService.handleReceivedNotification (UnifiedPush entry point) is unchanged in the range. Both prodWebsiteRelease and prodStoreRelease assemble fully with dependency verification passing; the full unit test suite passes.
