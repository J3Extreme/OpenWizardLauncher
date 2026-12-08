package com.sec.android.app.twlauncher;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

/* JADX INFO: loaded from: classes.dex */
public class UserFolder extends Folder implements DropTarget {
    public UserFolder(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    static UserFolder fromXml(Context context) {
        return (UserFolder) LayoutInflater.from(context).inflate(R.layout.user_folder, (ViewGroup) null);
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public boolean acceptDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        ItemInfo item = (ItemInfo) dragInfo;
        int itemType = item.itemType;
        return (itemType == 0 || itemType == 1) && item.container != this.mInfo.id;
    }

    public Rect estimateDropLocation(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo, Rect recycle) {
        return null;
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        ApplicationInfo item = (ApplicationInfo) dragInfo;
        if (item.container == -1) {
            item = new ApplicationInfo(item);
        }
        ((ArrayAdapter) this.mContent.getAdapter()).add((ApplicationInfo) dragInfo);
        LauncherModel.addOrMoveItemInDatabase(this.mLauncher, item, this.mInfo.id, 0, 0, 0);
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragEnter(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragOver(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragExit(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    @Override // com.sec.android.app.twlauncher.Folder, com.sec.android.app.twlauncher.DragSource
    public void onDropCompleted(View target, boolean success) {
        if (success) {
            ArrayAdapter<ApplicationInfo> adapter = (ArrayAdapter) this.mContent.getAdapter();
            adapter.remove(this.mDragItem);
        }
    }

    @Override // com.sec.android.app.twlauncher.Folder
    void bind(FolderInfo info) {
        super.bind(info);
        setContentAdapter(new ApplicationsAdapter(getContext(), ((UserFolderInfo) info).contents));
    }

    @Override // com.sec.android.app.twlauncher.Folder
    void onOpen() {
        super.onOpen();
        requestFocus();
    }
}
