package com.sec.android.app.twlauncher;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;

/* JADX INFO: loaded from: classes.dex */
public class Folder extends LinearLayout implements View.OnClickListener, View.OnLongClickListener, AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener, DragSource {
    protected Button mCloseButton;
    protected AbsListView mContent;
    protected ApplicationInfo mDragItem;
    protected DragController mDragger;
    protected FolderInfo mInfo;
    protected Launcher mLauncher;

    public Folder(Context context, AttributeSet attrs) {
        super(context, attrs);
        setAlwaysDrawnWithCacheEnabled(false);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mContent = (AbsListView) findViewById(R.id.folder_content);
        this.mContent.setOnItemClickListener(this);
        this.mContent.setOnItemLongClickListener(this);
        this.mCloseButton = (Button) findViewById(R.id.folder_close);
        this.mCloseButton.setOnClickListener(this);
        this.mCloseButton.setOnLongClickListener(this);
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView parent, View v, int position, long id) {
        ApplicationInfo app = (ApplicationInfo) parent.getItemAtPosition(position);
        this.mLauncher.startActivitySafely(app.intent);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        this.mLauncher.closeFolder(this);
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View v) {
        this.mLauncher.closeFolder(this);
        this.mLauncher.showRenameDialog(this.mInfo);
        return true;
    }

    @Override // android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
        if (!view.isInTouchMode()) {
            return false;
        }
        ApplicationInfo app = (ApplicationInfo) parent.getItemAtPosition(position);
        this.mDragger.startDrag(view, this, app, 1);
        this.mLauncher.closeFolder(this);
        this.mDragItem = app;
        return true;
    }

    public void setDragger(DragController dragger) {
        this.mDragger = dragger;
    }

    @Override // com.sec.android.app.twlauncher.DragSource
    public void onDropCompleted(View target, boolean success) {
    }

    void setContentAdapter(BaseAdapter adapter) {
        this.mContent.setAdapter(adapter);
    }

    void notifyDataSetChanged() {
        ((BaseAdapter) this.mContent.getAdapter()).notifyDataSetChanged();
    }

    void setLauncher(Launcher launcher) {
        this.mLauncher = launcher;
    }

    FolderInfo getInfo() {
        return this.mInfo;
    }

    void onOpen() {
        this.mContent.requestLayout();
    }

    void onClose() {
        Workspace workspace = this.mLauncher.getWorkspace();
        workspace.getChildAt(workspace.getCurrentScreen()).requestFocus();
    }

    void bind(FolderInfo info) {
        this.mInfo = info;
        this.mCloseButton.setText(info.title);
    }
}
