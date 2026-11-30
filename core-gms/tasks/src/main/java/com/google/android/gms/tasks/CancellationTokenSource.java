package com.google.android.gms.tasks;

import androidx.annotation.Keep;

import org.microg.gms.tasks.CancellationTokenImpl;

@Keep
public class CancellationTokenSource {

  private final CancellationTokenImpl token = new CancellationTokenImpl();

  public CancellationToken getToken() {
    return token;
  }

  public void cancel() {
    token.cancel();
  }
}
