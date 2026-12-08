package com.sec.android.app.twlauncher;

import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes.dex */
class ApplicationInfo extends ItemInfo {
    int badgeCount;
    Drawable bg;
    int cellNum;
    boolean customIcon;
    int editCellNum;
    int editPageNum;
    int editTopNum;
    boolean filtered;
    Drawable icon;
    Intent.ShortcutIconResource iconResource;
    Intent intent;
    boolean isUpdated;
    int pageNum;
    boolean systemApp;
    CharSequence title;
    int topNum;

    ApplicationInfo() {
        this.topNum = LauncherModel.DEFAULT_NUMBER;
        this.pageNum = LauncherModel.DEFAULT_NUMBER;
        this.cellNum = LauncherModel.DEFAULT_NUMBER;
        this.editTopNum = LauncherModel.DEFAULT_NUMBER;
        this.editPageNum = LauncherModel.DEFAULT_NUMBER;
        this.editCellNum = LauncherModel.DEFAULT_NUMBER;
        this.itemType = 1;
    }

    public ApplicationInfo(ApplicationInfo info) {
        super(info);
        this.topNum = LauncherModel.DEFAULT_NUMBER;
        this.pageNum = LauncherModel.DEFAULT_NUMBER;
        this.cellNum = LauncherModel.DEFAULT_NUMBER;
        this.editTopNum = LauncherModel.DEFAULT_NUMBER;
        this.editPageNum = LauncherModel.DEFAULT_NUMBER;
        this.editCellNum = LauncherModel.DEFAULT_NUMBER;
        this.title = info.title.toString();
        this.intent = new Intent(info.intent);
        if (info.iconResource != null) {
            this.iconResource = new Intent.ShortcutIconResource();
            this.iconResource.packageName = info.iconResource.packageName;
            this.iconResource.resourceName = info.iconResource.resourceName;
        }
        this.icon = info.icon;
        this.filtered = info.filtered;
        this.customIcon = info.customIcon;
        this.systemApp = info.systemApp;
        this.topNum = info.topNum;
        this.pageNum = info.pageNum;
        this.cellNum = info.cellNum;
        this.isUpdated = info.isUpdated;
        this.bg = info.bg;
        this.editTopNum = info.editTopNum;
        this.editPageNum = info.editPageNum;
        this.editCellNum = info.editCellNum;
        this.badgeCount = info.badgeCount;
    }

    final void setActivity(ComponentName className, int launchFlags) {
        this.intent = new Intent("android.intent.action.MAIN");
        this.intent.addCategory("android.intent.category.LAUNCHER");
        this.intent.setComponent(className);
        this.intent.setFlags(launchFlags);
        this.itemType = 0;
    }

    @Override // com.sec.android.app.twlauncher.ItemInfo
    void onAddToDatabase(ContentValues values) {
        super.onAddToDatabase(values);
        String titleStr = this.title != null ? this.title.toString() : null;
        values.put(LauncherSettings.BaseLauncherColumns.TITLE, titleStr);
        String uri = this.intent != null ? this.intent.toUri(0) : null;
        values.put(LauncherSettings.BaseLauncherColumns.INTENT, uri);
        if (this.customIcon) {
            values.put(LauncherSettings.BaseLauncherColumns.ICON_TYPE, (Integer) 1);
            Bitmap bitmap = ((FastBitmapDrawable) this.icon).getBitmap();
            writeBitmap(values, bitmap);
        } else {
            values.put(LauncherSettings.BaseLauncherColumns.ICON_TYPE, (Integer) 0);
            if (this.iconResource != null) {
                values.put(LauncherSettings.BaseLauncherColumns.ICON_PACKAGE, this.iconResource.packageName);
                values.put(LauncherSettings.BaseLauncherColumns.ICON_RESOURCE, this.iconResource.resourceName);
            }
        }
    }

    public String toString() {
        return this.title.toString();
    }
}
