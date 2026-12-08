package com.sec.android.app.twlauncher;

/* JADX INFO: loaded from: classes.dex */
class Widget extends ItemInfo {
    int layoutResource;

    Widget() {
    }

    static Widget makeSearch() {
        Widget w = new Widget();
        w.itemType = 1001;
        w.spanX = 4;
        w.spanY = 1;
        w.layoutResource = R.layout.widget_search;
        return w;
    }
}
