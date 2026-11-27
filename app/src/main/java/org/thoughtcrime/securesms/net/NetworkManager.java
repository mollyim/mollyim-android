package org.thoughtcrime.securesms.net;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebViewFeature;

import org.signal.core.util.AppForegroundObserver;
import org.signal.core.util.concurrent.SignalExecutors;
import org.signal.core.util.eventbus.EventBus;
import org.signal.core.util.logging.Log;
import org.thoughtcrime.securesms.R;
import org.thoughtcrime.securesms.dependencies.AppDependencies;
import org.thoughtcrime.securesms.events.NetworkAvailableEvent;

import java.util.Objects;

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

  public void setProxySocksPort(int port) {
    proxySocksPort = port;
  }

  public void setProxySocksHost(String host) {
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

    if (proxyType == ProxyType.SOCKS5) {
      newProxy = new SocksProxy(proxySocksHost, proxySocksPort);
    } else if (proxyType == ProxyType.ORBOT) {
      newProxy = new SocksProxy(OrbotHelper.DEFAULT_PROXY_HOST, proxyOrbotPort);
    } else {
      newProxy = null;
    }

    return configureProxy(newProxy);
  }

  private synchronized boolean configureProxy(SocksProxy newProxy) {
    if (!hasProxyChanged(existingProxy, newProxy)) {
      return false;
    }

    Networking.setSocksProxy(newProxy);
    existingProxy = newProxy;

    if (WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
      SignalExecutors.UNBOUNDED.execute(() -> {
        if (newProxy != null) {
          String newProxyUrl = newProxy.getUrl();
          if (newProxyUrl == null) {
            newProxyUrl = "socks://proxy.invalid";
          }
          // setProxyOverride crashes the WebView if it isn't initialized
          // https://github.com/chromium/chromium/blob/a5d78c16435db362924377e57317f0fc9d375e44/android_webview/java/src/org/chromium/android_webview/WebViewChromiumRunQueue.java#L50
          if (Looper.myLooper() == null) Looper.prepare();
          new WebView(application);
          final ProxyConfig proxyConfig = new ProxyConfig.Builder()
                                                         .addProxyRule(newProxyUrl)
                                                         .build();
          ProxyController.getInstance().setProxyOverride(proxyConfig, Runnable::run, this::onProxyOverrideComplete);
        } else {
          ProxyController.getInstance().clearProxyOverride(Runnable::run, this::onProxyOverrideComplete);
        }
      });
    }

    return true;
  }

  private void onProxyOverrideComplete() {
    Log.d(TAG, "onProxyOverrideComplete");
  }

  static private boolean hasProxyChanged(SocksProxy existingProxy, SocksProxy newProxy) {
    return !Objects.equals(existingProxy, newProxy);
  }

  final class OrbotStatusCallback extends OrbotHelper.SimpleStatusCallback {

    @Override
    public void onEnabled(Intent statusIntent) {
      Log.i(TAG, "[OrbotHelper] onEnabled");
      int socksPort = getSocksPort(statusIntent);
      synchronized (orbotHelper) {
        if (proxyOrbotPort != socksPort) {
          if (proxyType == ProxyType.ORBOT) {
            if (configureProxy(new SocksProxy(OrbotHelper.DEFAULT_PROXY_HOST, socksPort))) {
              AppDependencies.resetNetwork(true);
            }
          }
          proxyOrbotPort = socksPort;
          if (AppForegroundObserver.isForegrounded()) {
            Toast.makeText(application, R.string.ProxyManager_successfully_started_orbot, Toast.LENGTH_SHORT).show();
          }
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
