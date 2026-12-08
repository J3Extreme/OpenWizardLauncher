package com.sec.android.app.twlauncher;

import android.content.Intent;
import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes.dex */
public class SamsungAppWidgetItem {
    public boolean defaultAppWidget;
    public String mClassName;
    public int mHorizontalHeight;
    public int mHorizontalWidth;
    public Intent mIntent;
    public String mPackageName;
    public int mVerticalHeight;
    public int mVerticalWidth;
    public Drawable mWidgetIcon;
    public int mWidgetPreview;
    public String mWidgetTitle;

    public SamsungAppWidgetItem(String packageName) {
        this.mVerticalWidth = 0;
        this.mVerticalHeight = 0;
        this.mHorizontalWidth = 0;
        this.mHorizontalHeight = 0;
        this.mPackageName = packageName;
    }

    public SamsungAppWidgetItem(String title, Drawable icon, int resPreview) {
        this.mVerticalWidth = 0;
        this.mVerticalHeight = 0;
        this.mHorizontalWidth = 0;
        this.mHorizontalHeight = 0;
        this.mClassName = null;
        this.mPackageName = null;
        this.mWidgetTitle = title;
        this.mWidgetIcon = icon;
        this.mWidgetPreview = resPreview;
    }

    public SamsungAppWidgetItem(String className, String packageName, String title, Drawable icon, int previewRes) {
        this.mVerticalWidth = 0;
        this.mVerticalHeight = 0;
        this.mHorizontalWidth = 0;
        this.mHorizontalHeight = 0;
        this.mClassName = className;
        this.mPackageName = packageName;
        this.mWidgetTitle = title;
        this.mWidgetIcon = icon;
        this.mWidgetPreview = previewRes;
    }

    public int getWidth(int orientation) {
        return orientation == 2 ? this.mHorizontalWidth : this.mVerticalWidth;
    }

    public int getHeight(int orientation) {
        return orientation == 2 ? this.mHorizontalHeight : this.mVerticalHeight;
    }
}
