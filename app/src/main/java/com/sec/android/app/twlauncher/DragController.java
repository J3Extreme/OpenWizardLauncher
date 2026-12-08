package com.sec.android.app.twlauncher;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public interface DragController {
    public static final int DRAG_ACTION_COPY = 1;
    public static final int DRAG_ACTION_COPY_AND_ICON_CENTER = 2;
    public static final int DRAG_ACTION_MOVE = 0;

    public interface DragListener {
        int getDragAnimationXOffset(View view);

        void onDragEnd();

        void onDragStart(View view, DragSource dragSource, Object obj, int i);
    }

    void startAnimation(View view, float f, float f2, float f3, float f4, float f5, float f6, int i);

    void startDrag(View view, DragSource dragSource, Object obj, int i);
}
