package com.sec.android.app.twlauncher;

import android.appwidget.AppWidgetHostView;
import android.content.ContentValues;

/* JADX INFO: loaded from: classes.dex */
class LauncherAppWidgetInfo extends ItemInfo {
    int appWidgetId;
    AppWidgetHostView hostView = null;

    LauncherAppWidgetInfo(int appWidgetId) {
        this.itemType = 4;
        this.appWidgetId = appWidgetId;
    }

    @Override // com.sec.android.app.twlauncher.ItemInfo
    void onAddToDatabase(ContentValues values) {
        super.onAddToDatabase(values);
        values.put("appWidgetId", Integer.valueOf(this.appWidgetId));
    }

    public String toString() {
        return Integer.toString(this.appWidgetId);
    }
}
