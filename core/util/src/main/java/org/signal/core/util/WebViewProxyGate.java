package org.signal.core.util;

import android.os.Handler;
import android.os.Looper;
import android.webkit.WebView;

import org.signal.core.util.logging.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

/** Serializes process-wide WebView proxy changes and keeps registered pages offline until applied. */
public final class WebViewProxyGate {
  private static final String TAG = Log.tag(WebViewProxyGate.class);
  private static final Handler MAIN = new Handler(Looper.getMainLooper());
  private static final List<Page> PAGES = new ArrayList<>();
  private static long generation;
  private static boolean ready;
  private static boolean running;
  private static Consumer<Runnable> desired;

  private WebViewProxyGate() {}

  public static synchronized boolean isReady() {
    return ready;
  }

  /** Invalidate readiness and stop active pages before publishing a new network policy. */
  public static long beginTransition() {
    final long ticket;
    final boolean hasPages;
    synchronized (WebViewProxyGate.class) {
      ticket = ++generation;
      ready = false;
      desired = null;
      PAGES.removeIf(page -> page.view.get() == null);
      hasPages = !PAGES.isEmpty();
    }
    if (hasPages) {
      if (Looper.myLooper() == Looper.getMainLooper()) {
        blockPagesIfCurrent(ticket);
      } else {
        CountDownLatch blocked = new CountDownLatch(1);
        MAIN.post(() -> { try { blockPagesIfCurrent(ticket); } finally { blocked.countDown(); } });
        try {
          blocked.await();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          throw new IllegalStateException("Interrupted while blocking WebViews", e);
        }
      }
    }
    return ticket;
  }

  /** Publish only the latest policy, after its pages have been blocked. */
  public static synchronized boolean commitTransition(long ticket, Runnable publish, Consumer<Runnable> operation) {
    if (ticket != generation) return false;
    publish.run();
    desired = operation;
    MAIN.post(WebViewProxyGate::reconcile);
    return true;
  }

  /** Must be called on the main thread before the page starts any navigation. */
  public static synchronized void loadWhenReady(WebView view, String url) {
    view.getSettings().setBlockNetworkLoads(true);
    PAGES.add(new Page(view, url));
    if (ready) {
      view.getSettings().setBlockNetworkLoads(false);
      view.loadUrl(url);
    }
  }

  public static synchronized void remove(WebView view) {
    if (view != null) {
      view.stopLoading();
      view.getSettings().setBlockNetworkLoads(true);
    }
    PAGES.removeIf(page -> page.view.get() == null || page.view.get() == view);
  }

  private static synchronized void reconcile() {
    blockPages();
    if (running || desired == null) return;
    running = true;
    long started = generation;
    Consumer<Runnable> operation = desired;
    try {
      operation.accept(() -> MAIN.post(() -> complete(started)));
    } catch (RuntimeException e) {
      running = false;
      Log.e(TAG, "Unable to apply WebView proxy policy", e);
      // Leave network loads blocked if the platform rejects the override.
    }
  }

  private static synchronized void blockPages() {
    forEachPage(page -> {
      WebView view = page.view.get();
      if (view != null) {
        view.stopLoading();
        view.getSettings().setBlockNetworkLoads(true);
      }
    });
  }

  private static synchronized void blockPagesIfCurrent(long ticket) {
    if (ticket == generation) blockPages();
  }

  private static synchronized void complete(long started) {
    running = false;
    if (started != generation) {
      reconcile();
      return;
    }
    ready = true;
    forEachPage(page -> {
      WebView view = page.view.get();
      if (view != null) {
        view.getSettings().setBlockNetworkLoads(false);
        view.loadUrl(page.url);
      }
    });
  }

  private static void forEachPage(Consumer<Page> action) {
    Iterator<Page> iterator = PAGES.iterator();
    while (iterator.hasNext()) {
      Page page = iterator.next();
      if (page.view.get() == null) iterator.remove();
      else action.accept(page);
    }
  }

  private static final class Page {
    final WeakReference<WebView> view;
    final String url;
    Page(WebView view, String url) {
      this.view = new WeakReference<>(view);
      this.url = url;
    }
  }
}
