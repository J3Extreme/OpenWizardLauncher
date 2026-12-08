package com.android.internal.telephony.gsm.stk;

import android.os.Parcel;
import android.os.Parcelable;

public class StkEventDownload implements Parcelable {
    public StkEventDownload(int val) {
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
    }

    public static final Parcelable.Creator<StkEventDownload> CREATOR = new Parcelable.Creator<StkEventDownload>() {
        @Override
        public StkEventDownload createFromParcel(Parcel in) {
            return new StkEventDownload(0);
        }

        @Override
        public StkEventDownload[] newArray(int size) {
            return new StkEventDownload[size];
        }
    };
}
