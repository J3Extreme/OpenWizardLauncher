package com.sec.android.app.twlauncher;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.widget.Toast;
import java.net.URISyntaxException;

/* JADX INFO: loaded from: classes.dex */
public class UninstallShortcutReceiver extends BroadcastReceiver {
    private static final String ACTION_UNINSTALL_SHORTCUT = "com.android.launcher.action.UNINSTALL_SHORTCUT";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent data) {
        if (ACTION_UNINSTALL_SHORTCUT.equals(data.getAction())) {
            Intent intent = (Intent) data.getParcelableExtra("android.intent.extra.shortcut.INTENT");
            String name = data.getStringExtra("android.intent.extra.shortcut.NAME");
            boolean duplicate = data.getBooleanExtra("duplicate", true);
            if (intent != null && name != null) {
                ContentResolver cr = context.getContentResolver();
                Cursor c = cr.query(LauncherSettings.Favorites.CONTENT_URI, new String[]{"_id", LauncherSettings.BaseLauncherColumns.INTENT}, "title=?", new String[]{name}, null);
                int intentIndex = c.getColumnIndexOrThrow(LauncherSettings.BaseLauncherColumns.INTENT);
                int idIndex = c.getColumnIndexOrThrow("_id");
                boolean changed = false;
                while (c.moveToNext()) {
                    try {
                        try {
                            if (intent.filterEquals(Intent.parseUri(c.getString(intentIndex), 0))) {
                                long id = c.getLong(idIndex);
                                Uri uri = LauncherSettings.Favorites.getContentUri(id, false);
                                cr.delete(uri, null, null);
                                changed = true;
                                if (!duplicate) {
                                    break;
                                }
                            } else {
                                continue;
                            }
                        } catch (URISyntaxException e) {
                        }
                    } catch (Throwable th) {
                        c.close();
                        throw th;
                    }
                }
                c.close();
                if (changed) {
                    cr.notifyChange(LauncherSettings.Favorites.CONTENT_URI, null);
                    Toast.makeText(context, context.getString(R.string.shortcut_uninstalled, name), 0).show();
                }
            }
        }
    }
}
