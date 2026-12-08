package com.android.internal.telephony;

import android.os.IInterface;
import android.os.RemoteException;

public interface ITelephony extends IInterface {
    boolean isOffhook() throws RemoteException;
    void showCallScreen() throws RemoteException;

    public abstract static class Stub extends android.os.Binder implements ITelephony {
        public static ITelephony asInterface(android.os.IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface("com.android.internal.telephony.ITelephony");
            if (iin instanceof ITelephony) {
                return (ITelephony) iin;
            }
            return null;
        }

        @Override
        public android.os.IBinder asBinder() {
            return this;
        }
    }
}
