package com.sec.android.app.twlauncher;

import android.content.ContentValues;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
class UserFolderInfo extends FolderInfo {
    ArrayList<ApplicationInfo> contents = new ArrayList<>();

    UserFolderInfo() {
        this.itemType = 2;
    }

    public void add(ApplicationInfo item) {
        this.contents.add(item);
    }

    @Override // com.sec.android.app.twlauncher.ItemInfo
    void onAddToDatabase(ContentValues values) {
        super.onAddToDatabase(values);
        values.put(LauncherSettings.BaseLauncherColumns.TITLE, this.title.toString());
    }
}
