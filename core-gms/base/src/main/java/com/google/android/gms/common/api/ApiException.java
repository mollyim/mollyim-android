package com.google.android.gms.common.api;

import androidx.annotation.Keep;

@Keep
public class ApiException extends Exception {

  protected final Status status;

  public ApiException(Status status) {
    this(status, null);
  }

  public ApiException(Status status, String message) {
    super(message, null);
    this.status = status;
  }

  public Status getStatus() {
    return status;
  }

  public int getStatusCode() {
    return status.getStatusCode();
  }

  public String getStatusMessage() {
    return status != null ? status.getStatusMessage() : null;
  }
}
