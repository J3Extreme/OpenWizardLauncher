package com.sec.android.app.twlauncher;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;

/* JADX INFO: loaded from: classes.dex */
public class LiveFolderIcon extends FolderIcon {
    public LiveFolderIcon(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public LiveFolderIcon(Context context) {
        super(context);
    }

    static LiveFolderIcon fromXml(int resId, Launcher launcher, ViewGroup group, LiveFolderInfo folderInfo) {
        LiveFolderIcon icon = (LiveFolderIcon) LayoutInflater.from(launcher).inflate(resId, group, false);
        Resources resources = launcher.getResources();
        Drawable d = folderInfo.icon;
        if (d == null) {
            d = Utilities.createIconThumbnail(resources.getDrawable(R.drawable.ic_launcher_folder), launcher);
            folderInfo.filtered = true;
        }
        icon.setCompoundDrawablesWithIntrinsicBounds((Drawable) null, d, (Drawable) null, (Drawable) null);
        icon.setText(folderInfo.title);
        icon.setTag(folderInfo);
        icon.setOnClickListener(launcher);
        return icon;
    }

    @Override // com.sec.android.app.twlauncher.FolderIcon, com.sec.android.app.twlauncher.DropTarget
    public boolean acceptDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        return false;
    }

    @Override // com.sec.android.app.twlauncher.FolderIcon, com.sec.android.app.twlauncher.DropTarget
    public void onDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    @Override // com.sec.android.app.twlauncher.FolderIcon, com.sec.android.app.twlauncher.DropTarget
    public void onDragEnter(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    @Override // com.sec.android.app.twlauncher.FolderIcon, com.sec.android.app.twlauncher.DropTarget
    public void onDragOver(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    @Override // com.sec.android.app.twlauncher.FolderIcon, com.sec.android.app.twlauncher.DropTarget
    public void onDragExit(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }
}
