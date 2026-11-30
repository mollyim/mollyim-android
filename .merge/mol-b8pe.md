---
id: mol-b8pe
status: closed
deps: []
links: []
created: 2026-11-29T00:58:17Z
type: task
priority: 1
assignee: parent
parent: mol-ik39
---
# Keep payments, donations, gift badges, and call quality stripped

The fork removed payments, donations, gift badges, Google Pay/Stripe, and call-quality feedback. Upstream v8.34.2..v8.37.3 continues evolving them: donate dropdown item (0eb5809250), payments activity launcher in settings (079e7818cf), donations settings entries (17093caa21), donation context menu string (c9ccf167f8), gift message layout (34d06475bc), in-app payment redemption fixes (01c9fe7c21, b1e119d1b2), manage-donations state fix (fb370b7b09), PaymentsValues/kotlin conversions (23bc45416d), checkout UX (d3cc25814e, 44de410c62?), CurrencyUtil fix (91cbae9a1e). Resolve ManageDonationsFragment.kt, PaymentsValues.kt, ConversationFragment.kt, AttachmentManager.java, MainActivity.kt and all other files where upstream payment references meet fork-stripped code so the features remain fully removed, no dangling references or resources remain, and Molly's own donate megaphone/URL behavior (Megaphones.java, RemoteMegaphoneRepository.kt) is preserved against upstream megaphone changes.

## Acceptance Criteria

No payments/donations/gift/call-quality code paths are re-introduced (grep for payments, donation, gift badge, call quality symbols in app sources vs fork-baseline); build compiles without payments modules/dependencies re-enabled; Molly donate megaphone and donate_url behavior intact.


## Notes

**2026-11-29T01:04:33Z**

Correction from analysis: PaymentsValues.kt is not absent in the fork - it is a Molly stub (80 lines, MOB_* keys retained, MobileCoin ledger functionality stripped) that conflicts against upstream's full kotlin conversion referencing lib/storage KeyValueStore. Resolution must keep payments non-functional (stub semantics) while reconciling imports; V268_RestorePaymentTable extra migration deliberately keeps DB schema parity with upstream, so payments table code stays as-is.

**2026-11-29T09:53:34Z**

Delivered in 44c82f6deb and completed in 30227d6b2d: ManageDonations keeps the neutered fork shape (no badges row, no in-app-payment launch); the payments recovery-phrase prompt is removed from advanced pin; donor-badge selection screens and their route registrations are deleted; PaymentsValues remains a compatibility stub. :app:compileProdWebsiteDebugKotlin passes.

**2026-11-29T13:41:54Z**

Accepted. The parked merge's resurrections are re-deleted (PaymentTransactionCheckJob — the fork registers its key as a FailingJob by design — and DonationsNavigation) and the donations route registration is removed from the settings router; the payments class-symbol scan against fork-baseline shows no payments/donation symbols beyond what the fork itself kept as neutered stubs (InAppPayment jobs, PaymentsValues stub, InAppPaymentsBottomSheetDelegate); ManageDonations keeps the neutered shape with no badges row or checkout launch; the payments cases are removed from the advanced pin test; Molly's donate megaphone (Megaphones.Event.DONATE_MOLLY) and donate_url behavior are preserved. Both release variants assemble and the full unit test suite passes.
