/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.screener

/**
 * The language a [StressMatrix] renders string resources in, by BCP-47 tag in [locale].
 */
sealed interface StressLanguage {
  val label: String
  val locale: String

  /**
   * A real translation, such as "de".
   *
   * MOLLY: Upstream generates pseudo-languages in debug builds. Molly's reduced build-logic does not carry
   * that generator, so the default stress matrix uses real translations instead.
   */
  data class Translation(override val locale: String) : StressLanguage {
    override val label: String = locale
  }
}
