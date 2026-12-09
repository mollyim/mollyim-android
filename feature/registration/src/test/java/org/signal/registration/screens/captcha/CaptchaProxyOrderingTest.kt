package org.signal.registration.screens.captcha

import android.app.Application
import android.webkit.WebView
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject
import org.robolectric.shadows.ShadowWebView
import org.signal.core.ui.CoreUiDependenciesRule
import org.signal.core.util.WebViewProxyGate
import org.signal.core.ui.compose.theme.SignalTheme
import java.util.function.Consumer

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, shadows = [CaptchaProxyOrderingTest.RecordingWebView::class])
class CaptchaProxyOrderingTest {
  @get:Rule val compose = createComposeRule()
  @get:Rule val dependencies = CoreUiDependenciesRule(ApplicationProvider.getApplicationContext())

  @Test fun `captcha waits for proxy override completion`() {
    var completion: Runnable? = null
    transition { completion = it }
    shadowOf(Looper.getMainLooper()).idle()
    RecordingWebView.loaded = null
    compose.setContent {
      SignalTheme { CaptchaScreen(CaptchaState(captchaUrl = "https://example.com/captcha"), {}) }
    }
    compose.waitForIdle()
    assertNull(RecordingWebView.loaded)
    completion!!.run()
    shadowOf(Looper.getMainLooper()).idle()
    assertEquals("https://example.com/captcha", RecordingWebView.loaded)

    var first: Runnable? = null
    var second: Runnable? = null
    RecordingWebView.loaded = null
    transition { first = it }
    shadowOf(Looper.getMainLooper()).idle()
    transition { second = it }
    shadowOf(Looper.getMainLooper()).idle()
    assertNull(second)
    first!!.run()
    shadowOf(Looper.getMainLooper()).idle()
    assertNull(RecordingWebView.loaded)
    second!!.run()
    shadowOf(Looper.getMainLooper()).idle()
    assertEquals("https://example.com/captcha", RecordingWebView.loaded)

    RecordingWebView.loaded = null
    transition(null)
    shadowOf(Looper.getMainLooper()).idle()
    assertNull(RecordingWebView.loaded)
    assertTrue(RecordingWebView.lastView!!.settings.blockNetworkLoads)

    compose.runOnIdle {
      val old = WebViewProxyGate.beginTransition()
      val current = WebViewProxyGate.beginTransition()
      assertTrue(WebViewProxyGate.commitTransition(current, {}, Runnable::run))
      assertFalse(WebViewProxyGate.commitTransition(old, {}, Runnable::run))
    }
  }

  private fun transition(operation: Consumer<Runnable>?) {
    compose.runOnIdle {
      val ticket = WebViewProxyGate.beginTransition()
      WebViewProxyGate.commitTransition(ticket, {}, operation)
    }
  }

  @Implements(WebView::class)
  class RecordingWebView : ShadowWebView() {
    @RealObject lateinit var actual: WebView
    companion object {
      var loaded: String? = null
      var lastView: WebView? = null
    }
    @Implementation override fun loadUrl(url: String) {
      loaded = url
      lastView = actual
    }
  }
}
