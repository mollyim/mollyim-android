---
id: mol-xad3
status: closed
deps: []
links: []
created: 2026-11-29T00:58:34Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Reconcile hidden contacts with block-unknown-contacts

Upstream added pre-release hidden contact support (a61f546bea) and updated its UX (714c361b4d), touching PrivacySettings*, RecipientPicker, RecipientTable, NewConversationActivity. The fork has blocking unknown contacts (MessageContentProcessor.shouldBlockSender instead of isBlocked, README feature) and stops creating recipients for unregistered system contacts (8637dc9549 upstream change aligns with that intent). Resolve privacy settings and recipient picker conflicts so hidden-contact UI does not conflict with Molly's block-unknown-contacts behavior and both features coexist coherently (hidden contacts is remote-config gated pre-release upstream).

## Acceptance Criteria

MessageContentProcessor keeps shouldBlockSender semantics; hidden contact screens integrate without removing block-unknown-contacts; conflicted recipient/privacy files resolved.


## Notes

**2026-11-29T09:53:34Z**

Delivered in 5e7167be27: block-unknown-contacts and upstream hidden contacts coexist in privacy state/events/screen/view model, and MessageContentProcessor keeps shouldBlockSender while taking upstream's stricter blocked-group-update rejection. :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:54Z**

Accepted. MessageContentProcessor keeps shouldBlockSender (MOLLY comment intact) while taking upstream's stricter blocked-group-update rejection; block-unknown-contacts and the remote-config-gated hidden contacts coexist in the privacy state/events/screen/view model; the full unit test suite (including conversation and recipient tests) passes.
