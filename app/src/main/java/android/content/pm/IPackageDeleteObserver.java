package android.content.pm;

import android.os.IInterface;

public interface IPackageDeleteObserver extends IInterface {
    void packageDeleted(boolean succeeded);

    public abstract static class Stub extends android.os.Binder implements IPackageDeleteObserver {
        public Stub() {
            this.attachInterface(this, "android.content.pm.IPackageDeleteObserver");
        }

        public static IPackageDeleteObserver asInterface(android.os.IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface("android.content.pm.IPackageDeleteObserver");
            if (iin instanceof IPackageDeleteObserver) {
                return (IPackageDeleteObserver) iin;
            }
            return null;
        }

        @Override
        public android.os.IBinder asBinder() {
            return this;
        }
    }
}
