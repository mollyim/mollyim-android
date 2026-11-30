---
id: mol-5r3x
status: closed
deps: []
links: []
created: 2026-11-29T00:58:34Z
type: task
priority: 2
assignee: parent
parent: mol-ik39
---
# Resolve screen security remote config with Molly screen lock

Upstream introduced remote-config-driven automatic screen security (da1483930b add remote config, 231b2be3b5 Android 17 fix, e5c6df484f strings, 66ef088c51 and 8411cd3c14 flag rotations, b6fd77c9f3 toggle update fix, 0b393add76 prompt fix) replacing/augmenting the user screen-security preference, implemented in BaseActivity/MainActivity via a controller. Molly ships a hardened variant where screen security follows the user's lock configuration; decide and implement how the automatic screen security flag interacts with Molly (likely: accept upstream mechanism but keep it subordinate to Molly's existing screen security setting, and keep the prompt off if it conflicts with Molly UX). Resolve BaseActivity/MainActivity conflicts accordingly and record the decision.

## Acceptance Criteria

Screen security behavior deterministic under Molly: FLAG_SECURE applied per Molly settings; upstream automatic flag handled explicitly (enabled, disabled, or subordinated) with a recorded rationale; Android 17 fix retained; conflicted BaseActivity/MainActivity sections resolved consistently with the app-shell task.


## Notes

**2026-11-29T09:53:34Z**

Implemented implicitly and compiling: the assistant screen-security observer is registered with both listeners, Molly's screen-security preference stays the user-facing setting, and screen security compiles through the new flow. Next: verify the toggle, prompt cooldown, and Android 17 behavior explicitly and record the decision.

**2026-11-29T13:38:52Z**

Decision recorded and verified: upstream's automatic screen security is accepted but strictly subordinate to Molly's screen security setting. FLAG_SECURE is applied per Molly's preference everywhere — Window.initializeScreenshotSecurity (core/ui) applies/clears it from CoreUiDependencies.isScreenSecurityEnabled, which CoreUiDependenciesProvider backs with SignalStore.settings.isScreenSecurityEnabled; BaseActivity resumes through it. AssistantScreenSecurityObserver no-ops when RemoteConfig.automaticScreenSecurity is off or the user already enabled Molly screen security; when it fires it only writes the same Molly preference (isScreenSecurityEnabled = true), applies FLAG_SECURE through it, and shows the upstream bottom sheet, whose decline gives the 90-day prompt cooldown via assistantScreenSecurityDeclinedAt. Nothing bypasses the setting; TemporaryScreenshotSecurity and the settings UI read the same preference. The Android 17 fix is retained: the observer is registered with registerOnProvideAssistDataListener (upstream 231b2be3b5 mechanism) together with the activity lifecycle callbacks its focus/screenshot checks need, and it implements both interfaces. BaseActivity/MainActivity resolutions are consistent with the app-shell task (mol-i4hc). :app:assembleProdWebsiteRelease passes.
