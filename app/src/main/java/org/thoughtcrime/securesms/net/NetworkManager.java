package org.thoughtcrime.securesms.net;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebViewFeature;

import org.signal.core.util.AppForegroundObserver;
import org.signal.core.util.WebViewProxyGate;
import org.signal.core.util.eventbus.EventBus;
import org.signal.core.util.logging.Log;
import org.thoughtcrime.securesms.R;
import org.thoughtcrime.securesms.dependencies.AppDependencies;
import org.thoughtcrime.securesms.events.NetworkAvailableEvent;

import java.util.Objects;
import java.util.function.Consumer;

import info.guardianproject.netcipher.proxy.OrbotHelper;

public class NetworkManager {

  private static final String TAG = Log.tag(NetworkManager.class);

  private final Application application;
  private final OrbotHelper orbotHelper;

  private OrbotStatusCallback orbotStatusCallback;

  private ProxyType proxyType;

  private String proxySocksHost;
  private int proxySocksPort;
  private int proxyOrbotPort;

  private SocksProxy existingProxy;
  private boolean webViewProxyInitialized;
  private long proxyChoiceRevision;

  private NetworkManager(@NonNull Application application,
                         @NonNull OrbotHelper orbotHelper) {
    this.application    = application;
    this.orbotHelper    = orbotHelper;
    this.proxyType      = ProxyType.NONE;
    this.proxySocksHost = SocksProxy.LOCAL_HOST;
    this.proxySocksPort = SocksProxy.INVALID_PORT;
    this.proxyOrbotPort = SocksProxy.INVALID_PORT;
  }

  @NonNull
  public static NetworkManager create(@NonNull Context context) {
    return new NetworkManager(AppDependencies.getApplication(), OrbotHelper.get(context));
  }

  public void setNetworkEnabled(boolean enabled) {
    Networking.setEnabled(enabled);
    if (enabled) {
      onNetworkEnabled();
    }
  }

  public boolean isProxyEnabled() {
    return proxyType != ProxyType.NONE;
  }

  public boolean isOrbotAvailable() {
    return orbotHelper.init();
  }

  public synchronized void setProxyChoice(ProxyType type) {
    proxyChoiceRevision++;
    if (orbotStatusCallback != null) {
      orbotHelper.removeStatusCallback(orbotStatusCallback);
      orbotStatusCallback = null;
    }

    proxyOrbotPort = SocksProxy.INVALID_PORT;
    proxyType = type;

    if (type == ProxyType.ORBOT && isOrbotAvailable()) {
      orbotStatusCallback = new OrbotStatusCallback();
      orbotHelper.addStatusCallback(orbotStatusCallback);
      orbotHelper.requestStart(application);
    }
  }

  public synchronized void setProxySocksPort(int port) {
    proxyChoiceRevision++;
    proxySocksPort = port;
  }

  public synchronized void setProxySocksHost(String host) {
    proxyChoiceRevision++;
    proxySocksHost = host;
  }

  public String getDefaultProxySocksHost() {
    return OrbotHelper.DEFAULT_PROXY_HOST;
  }

  public int getDefaultProxySocksPort() {
    return OrbotHelper.DEFAULT_PROXY_SOCKS_PORT;
  }

  public boolean applyProxyConfig() {
    SocksProxy newProxy;
    long revision;
    synchronized (this) {
      revision = proxyChoiceRevision;
      if (proxyType == ProxyType.SOCKS5) {
        newProxy = new SocksProxy(proxySocksHost, proxySocksPort);
      } else if (proxyType == ProxyType.ORBOT) {
        newProxy = new SocksProxy(OrbotHelper.DEFAULT_PROXY_HOST, proxyOrbotPort);
      } else {
        newProxy = null;
      }
    }
    return configureProxy(newProxy, revision);
  }

  private boolean configureProxy(SocksProxy newProxy, long expectedRevision) {
    synchronized (this) {
      if (expectedRevision != proxyChoiceRevision) return false;
      if (webViewProxyInitialized && !hasProxyChanged(existingProxy, newProxy) && WebViewProxyGate.isReady()) return false;
    }
    long transition = WebViewProxyGate.beginTransition();
    Consumer<Runnable> operation;
    if (WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
      // Runs on the main thread via WebViewProxyGate: newer WebView versions throw
      // "Must be started before we block!" when ProxyController is used from a
      // background thread before the WebView engine has been initialized.
      operation = completion -> {
        if (newProxy != null) {
          String newProxyUrl = newProxy.getUrl();
          if (newProxyUrl == null) {
            newProxyUrl = "socks://proxy.invalid";
          }
          final ProxyConfig proxyConfig = new ProxyConfig.Builder()
                                                         .addProxyRule(newProxyUrl)
                                                         .removeImplicitRules()
                                                         .build();
          ProxyController.getInstance().setProxyOverride(proxyConfig, Runnable::run, completion);
        } else {
          ProxyController.getInstance().clearProxyOverride(Runnable::run, completion);
        }
      };
    } else {
      operation = newProxy == null ? Runnable::run : null;
    }
    synchronized (this) {
      if (expectedRevision == proxyChoiceRevision) {
        boolean proxyChanged = hasProxyChanged(existingProxy, newProxy);
        boolean committed = WebViewProxyGate.commitTransition(transition, () -> {
          Networking.setSocksProxy(newProxy);
          existingProxy = newProxy;
          webViewProxyInitialized = true;
        }, operation);
        return committed && proxyChanged;
      }
    }
    if (applyProxyConfig()) AppDependencies.resetNetwork(true);
    return false;
  }

  static private boolean hasProxyChanged(SocksProxy existingProxy, SocksProxy newProxy) {
    return !Objects.equals(existingProxy, newProxy);
  }

  final class OrbotStatusCallback extends OrbotHelper.SimpleStatusCallback {

    @Override
    public void onEnabled(Intent statusIntent) {
      Log.i(TAG, "[OrbotHelper] onEnabled");
      int socksPort = getSocksPort(statusIntent);
      boolean changed;
      boolean useOrbot;
      long revision;
      synchronized (NetworkManager.this) {
        if (orbotStatusCallback != this || proxyType != ProxyType.ORBOT) return;
        changed = proxyOrbotPort != socksPort;
        proxyOrbotPort = socksPort;
        if (changed) proxyChoiceRevision++;
        useOrbot = proxyType == ProxyType.ORBOT;
        revision = proxyChoiceRevision;
      }
      if (changed) {
        if (useOrbot) new Handler(Looper.getMainLooper()).post(() -> {
          if (configureProxy(new SocksProxy(OrbotHelper.DEFAULT_PROXY_HOST, socksPort), revision)) {
            AppDependencies.resetNetwork(true);
          }
        });
        if (AppForegroundObserver.isForegrounded()) {
          Toast.makeText(application, R.string.ProxyManager_successfully_started_orbot, Toast.LENGTH_SHORT).show();
        }
      }
      orbotHelper.removeStatusCallback(this);
    }

    @Override
    public void onStatusTimeout() {
      Log.i(TAG, "[OrbotHelper] onStatusTimeout");
      if (isOrbotAvailable()) {
        orbotHelper.requestStart(application);
      } else {
        orbotHelper.removeStatusCallback(this);
      }
    }

    private int getSocksPort(Intent status) {
      return status.getIntExtra(OrbotHelper.EXTRA_PROXY_PORT_SOCKS,
                                OrbotHelper.DEFAULT_PROXY_SOCKS_PORT);
    }
  }

  static private void onNetworkEnabled() {
    EventBus.getDefault().post(new NetworkAvailableEvent());
  }
}
