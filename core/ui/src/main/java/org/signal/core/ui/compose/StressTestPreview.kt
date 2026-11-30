/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.core.ui.compose

import androidx.compose.ui.tooling.preview.Preview

/**
 * Every config a layout stress test checks by default, as previews, so a failing one can be opened by name.
 *
 * The French and German previews use the app's real translations, which the default stress matrix renders
 * instead of upstream's generated pseudo-languages. StressTestPreviewTest in :screener fails when these drift
 * from the stress tests.
 */
@Preview(name = "phone", device = "spec:width=360dp,height=780dp", group = "stress test")
@Preview(name = "phone + font 2x", device = "spec:width=360dp,height=780dp", fontScale = 2f, group = "stress test")
@Preview(name = "landscape + display 1.3x + RTL + fr", device = "spec:width=600dp,height=277dp", locale = "b+fr+Arab", group = "stress test")
@Preview(name = "tablet + font 2x + RTL + de", device = "spec:width=1280dp,height=800dp", fontScale = 2f, locale = "b+de+Arab", group = "stress test")
@Preview(name = "landscape + display 1.3x + font 2x + de", device = "spec:width=600dp,height=277dp", fontScale = 2f, locale = "de", group = "stress test")
@Preview(name = "tablet + fr", device = "spec:width=1280dp,height=800dp", locale = "fr", group = "stress test")
@Preview(name = "phone + display 1.3x + RTL", device = "spec:width=277dp,height=600dp", locale = "b+en+Arab", group = "stress test")
@Preview(name = "phone + de", device = "spec:width=360dp,height=780dp", locale = "de", group = "stress test")
@Preview(name = "phone + font 2x + fr", device = "spec:width=360dp,height=780dp", fontScale = 2f, locale = "fr", group = "stress test")
@Preview(name = "landscape", device = "spec:width=780dp,height=360dp", group = "stress test")
@Preview(name = "tablet + display 1.3x", device = "spec:width=985dp,height=615dp", group = "stress test")
annotation class StressTestPreview
