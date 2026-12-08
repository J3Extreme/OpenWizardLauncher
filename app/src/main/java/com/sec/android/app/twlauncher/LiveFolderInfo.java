package com.sec.android.app.twlauncher;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;

/* JADX INFO: loaded from: classes.dex */
class LiveFolderInfo extends FolderInfo {
    Intent baseIntent;
    int displayMode;
    boolean filtered;
    Drawable icon;
    Intent.ShortcutIconResource iconResource;
    Uri uri;

    LiveFolderInfo() {
        this.itemType = 3;
    }

    @Override // com.sec.android.app.twlauncher.ItemInfo
    void onAddToDatabase(ContentValues values) {
        super.onAddToDatabase(values);
        values.put(LauncherSettings.BaseLauncherColumns.TITLE, this.title.toString());
        values.put("uri", this.uri.toString());
        if (this.baseIntent != null) {
            values.put(LauncherSettings.BaseLauncherColumns.INTENT, this.baseIntent.toUri(0));
        }
        values.put(LauncherSettings.BaseLauncherColumns.ICON_TYPE, (Integer) 0);
        values.put("displayMode", Integer.valueOf(this.displayMode));
        if (this.iconResource != null) {
            values.put(LauncherSettings.BaseLauncherColumns.ICON_PACKAGE, this.iconResource.packageName);
            values.put(LauncherSettings.BaseLauncherColumns.ICON_RESOURCE, this.iconResource.resourceName);
        }
    }
}
