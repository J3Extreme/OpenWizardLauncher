package com.sec.android.app.twlauncher;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.TransitionDrawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;

/* JADX INFO: loaded from: classes.dex */
public class DeleteZone extends ImageView implements DragController.DragListener, DropTarget {
    private static final int ANIMATION_DURATION = 200;
    private static final int ORIENTATION_HORIZONTAL = 1;
    private static final int TRANSITION_DURATION = 250;
    private DragLayer mDragLayer;
    private View mHandle;
    private Animation mHandleInAnimation;
    private Animation mHandleOutAnimation;
    private AnimationSet mInAnimation;
    private Launcher mLauncher;
    private final int[] mLocation;
    private int mOrientation;
    private AnimationSet mOutAnimation;
    private final RectF mRegion;
    private TransitionDrawable mTransition;
    private boolean mTrashMode;

    public DeleteZone(Context context) {
        super(context);
        this.mLocation = new int[2];
        this.mRegion = new RectF();
    }

    public DeleteZone(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public DeleteZone(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mLocation = new int[2];
        this.mRegion = new RectF();
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.DeleteZone, defStyle, 0);
        this.mOrientation = a.getInt(R.styleable.DeleteZone_direction, 1);
        a.recycle();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mTransition = (TransitionDrawable) getBackground();
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public boolean acceptDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        return true;
    }

    public Rect estimateDropLocation(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo, Rect recycle) {
        return null;
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        ItemInfo item = (ItemInfo) dragInfo;
        if (item.container != -1) {
            LauncherModel model = Launcher.getModel();
            if (item.container == -100) {
                if (item instanceof SamsungAppWidgetInfo) {
                    model.removeDesktopSamsungAppWidget((SamsungAppWidgetInfo) item);
                } else if (item instanceof LauncherAppWidgetInfo) {
                    model.removeDesktopAppWidget((LauncherAppWidgetInfo) item);
                } else {
                    model.removeDesktopItem(item);
                }
            } else if (source instanceof UserFolder) {
                UserFolder userFolder = (UserFolder) source;
                model.removeUserFolderItem((UserFolderInfo) userFolder.getInfo(), item);
            }
            if (item instanceof UserFolderInfo) {
                UserFolderInfo userFolderInfo = (UserFolderInfo) item;
                LauncherModel.deleteUserFolderContentsFromDatabase(this.mLauncher, userFolderInfo);
                model.removeUserFolder(userFolderInfo);
            } else if (item instanceof LauncherAppWidgetInfo) {
                LauncherAppWidgetInfo launcherAppWidgetInfo = (LauncherAppWidgetInfo) item;
                LauncherAppWidgetHost appWidgetHost = this.mLauncher.getAppWidgetHost();
                if (appWidgetHost != null) {
                    appWidgetHost.deleteAppWidgetId(launcherAppWidgetInfo.appWidgetId);
                }
            } else if (item instanceof SamsungAppWidgetInfo) {
                SamsungAppWidgetInfo info = (SamsungAppWidgetInfo) item;
                SamsungWidgetPackageManager manager = SamsungWidgetPackageManager.getInstance(this.mLauncher);
                manager.destroyWidget(this.mLauncher, info);
            }
            LauncherModel.deleteItemFromDatabase(this.mLauncher, item);
        }
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragEnter(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        this.mTransition.reverseTransition(TRANSITION_DURATION);
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragOver(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragExit(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        this.mTransition.reverseTransition(TRANSITION_DURATION);
    }

    @Override // com.sec.android.app.twlauncher.DragController.DragListener
    public void onDragStart(View v, DragSource source, Object info, int dragAction) {
        ItemInfo item = (ItemInfo) info;
        if (item != null) {
            this.mTrashMode = true;
            createAnimations();
            int[] location = this.mLocation;
            getLocationOnScreen(location);
            this.mRegion.set(location[0], location[1], (location[0] + getRight()) - getLeft(), (location[1] + getBottom()) - getTop());
            this.mDragLayer.setDeleteRegion(this.mRegion);
            this.mTransition.resetTransition();
            startAnimation(this.mInAnimation);
            this.mHandle.startAnimation(this.mHandleOutAnimation);
            setVisibility(0);
            this.mHandle.setVisibility(8);
        }
    }

    @Override // com.sec.android.app.twlauncher.DragController.DragListener
    public void onDragEnd() {
        if (this.mTrashMode) {
            this.mTrashMode = false;
            this.mDragLayer.setDeleteRegion(null);
            startAnimation(this.mOutAnimation);
            this.mHandle.startAnimation(this.mHandleInAnimation);
            setVisibility(8);
            this.mHandle.setVisibility(0);
        }
    }

    private void createAnimations() {
        if (this.mInAnimation == null) {
            this.mInAnimation = new FastAnimationSet();
            AnimationSet animationSet = this.mInAnimation;
            animationSet.setInterpolator(new AccelerateInterpolator());
            animationSet.addAnimation(new AlphaAnimation(0.0f, 1.0f));
            if (this.mOrientation == 1) {
                animationSet.addAnimation(new TranslateAnimation(0, 0.0f, 0, 0.0f, 1, 1.0f, 1, 0.0f));
            } else {
                animationSet.addAnimation(new TranslateAnimation(1, 1.0f, 1, 0.0f, 0, 0.0f, 0, 0.0f));
            }
            animationSet.setStartOffset(200L);
            animationSet.setDuration(200L);
        }
        if (this.mHandleInAnimation == null) {
            if (this.mOrientation == 1) {
                this.mHandleInAnimation = new TranslateAnimation(0, 0.0f, 0, 0.0f, 1, 1.0f, 1, 0.0f);
            } else {
                this.mHandleInAnimation = new TranslateAnimation(1, 1.0f, 1, 0.0f, 0, 0.0f, 0, 0.0f);
            }
            this.mHandleInAnimation.setStartOffset(200L);
            this.mHandleInAnimation.setDuration(200L);
        }
        if (this.mOutAnimation == null) {
            this.mOutAnimation = new FastAnimationSet();
            AnimationSet animationSet2 = this.mOutAnimation;
            animationSet2.setInterpolator(new AccelerateInterpolator());
            animationSet2.addAnimation(new AlphaAnimation(1.0f, 0.0f));
            if (this.mOrientation == 1) {
                animationSet2.addAnimation(new FastTranslateAnimation(0, 0.0f, 0, 0.0f, 1, 0.0f, 1, 1.0f));
            } else {
                animationSet2.addAnimation(new FastTranslateAnimation(1, 0.0f, 1, 1.0f, 0, 0.0f, 0, 0.0f));
            }
            animationSet2.setDuration(200L);
        }
        if (this.mHandleOutAnimation == null) {
            if (this.mOrientation == 1) {
                this.mHandleOutAnimation = new FastTranslateAnimation(0, 0.0f, 0, 0.0f, 1, 0.0f, 1, 1.0f);
            } else {
                this.mHandleOutAnimation = new FastTranslateAnimation(1, 0.0f, 1, 1.0f, 0, 0.0f, 0, 0.0f);
            }
            this.mHandleOutAnimation.setDuration(200L);
        }
    }

    void setLauncher(Launcher launcher) {
        this.mLauncher = launcher;
    }

    void setDragController(DragLayer dragLayer) {
        this.mDragLayer = dragLayer;
    }

    void setHandle(View view) {
        this.mHandle = view;
    }

    private static class FastTranslateAnimation extends TranslateAnimation {
        public FastTranslateAnimation(int fromXType, float fromXValue, int toXType, float toXValue, int fromYType, float fromYValue, int toYType, float toYValue) {
            super(fromXType, fromXValue, toXType, toXValue, fromYType, fromYValue, toYType, toYValue);
        }

        @Override // android.view.animation.Animation
        public boolean willChangeTransformationMatrix() {
            return true;
        }

        @Override // android.view.animation.Animation
        public boolean willChangeBounds() {
            return false;
        }
    }

    private static class FastAnimationSet extends AnimationSet {
        FastAnimationSet() {
            super(false);
        }

        @Override // android.view.animation.AnimationSet, android.view.animation.Animation
        public boolean willChangeTransformationMatrix() {
            return true;
        }

        @Override // android.view.animation.AnimationSet, android.view.animation.Animation
        public boolean willChangeBounds() {
            return false;
        }
    }

    @Override // com.sec.android.app.twlauncher.DragController.DragListener
    public int getDragAnimationXOffset(View v) {
        return 0;
    }
}
