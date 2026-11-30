package com.google.android.gms.common.api;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.Keep;
import androidx.annotation.NonNull;

import java.util.Objects;

@Keep
public class Status implements Parcelable {

  public static final Status SUCCESS = new Status(0, null);
  public static final Status CANCELED = new Status(16, null);
  public static final Status INTERNAL_ERROR = new Status(8, null);

  private final int statusCode;
  private final String statusMessage;

  public Status(int statusCode, String statusMessage) {
    this.statusCode = statusCode;
    this.statusMessage = statusMessage;
  }

  public int getStatusCode() {
    return statusCode;
  }

  public String getStatusMessage() {
    return statusMessage;
  }

  public boolean isSuccess() {
    return statusCode == 0;
  }

  @Override
  public boolean equals(Object other) {
    if (!(other instanceof final Status status)) {
      return false;
    }
    return statusCode == status.statusCode
        && (Objects.equals(statusMessage, status.statusMessage));
  }

  @Override
  public int hashCode() {
    int result = statusCode;
    result = 31 * result + (statusMessage != null ? statusMessage.hashCode() : 0);
    return result;
  }

  @Override
  @NonNull
  public String toString() {
    return "Status{statusCode=" + statusCode + ", statusMessage='" + statusMessage + "'}";
  }

  @Override
  public int describeContents() {
    return 0;
  }

  @Override
  public void writeToParcel(Parcel out, int flags) {
    out.writeInt(statusCode);
    out.writeString(statusMessage);
  }

  public static final Creator<Status> CREATOR = new Creator<Status>() {
    @Override
    public Status createFromParcel(Parcel in) {
      return new Status(in.readInt(), in.readString());
    }

    @Override
    public Status[] newArray(int size) {
      return new Status[size];
    }
  };
}
