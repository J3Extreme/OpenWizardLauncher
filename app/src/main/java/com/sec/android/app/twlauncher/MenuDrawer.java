package com.sec.android.app.twlauncher;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

/* JADX INFO: loaded from: classes.dex */
public class MenuDrawer extends FrameLayout implements DropTarget {
    private MenuManager mMenuManager;
    private ProgressBar mProgressBar;

    public MenuDrawer(Context context) {
        this(context, null);
    }

    public MenuDrawer(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MenuDrawer(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mProgressBar = (ProgressBar) getChildAt(0);
        this.mProgressBar.setIndeterminate(true);
        this.mMenuManager = (MenuManager) getChildAt(1);
    }

    public void setEnabledProgress(boolean enabled) {
        if (enabled) {
            this.mProgressBar.setVisibility(0);
        } else {
            this.mProgressBar.setVisibility(8);
        }
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public boolean acceptDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        return true;
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragEnter(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        this.mMenuManager.onDragEnter(source, x, y, xOffset, yOffset, dragInfo);
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragExit(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        this.mMenuManager.onDragExit(source, x, y, xOffset, yOffset, dragInfo);
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragOver(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        this.mMenuManager.onDragOver(source, x, y, xOffset, yOffset, dragInfo);
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        this.mMenuManager.onDrop(source, x, y, xOffset, yOffset, dragInfo);
    }
}
