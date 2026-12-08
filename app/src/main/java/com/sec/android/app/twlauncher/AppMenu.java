package com.sec.android.app.twlauncher;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.Scroller;

/* JADX INFO: loaded from: classes.dex */
public class AppMenu extends FrameLayout {
    public static final int COLUMN_NUM = 4;
    private int mAppHeight;
    private int mAppWidth;
    private Animate[] mChildAnimate;
    private int mDeleteIconRightOffset;
    private int mDeleteIconTopOffset;
    private Bitmap mEditBg;
    private int mEditIndex;
    private int mEditLeftOffset;
    private int mEditTopOffset;
    private boolean mEnabledChildAnimation;
    private int mIconWidth;
    private Bitmap mImage;
    private int mLRPadding;
    private int mOrientation;
    private Paint mPaint;
    private Rect mTmpRect;
    private int mTopOffset;
    private int mVerticalSpace;

    public AppMenu(Context context) {
        this(context, (AttributeSet) null);
    }

    public AppMenu(Context context, int orientation) {
        super(context);
        this.mOrientation = 1;
        this.mChildAnimate = new Animate[64];
        this.mTmpRect = new Rect();
        this.mEditIndex = -1;
        this.mOrientation = orientation;
        init();
    }

    public AppMenu(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AppMenu(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mOrientation = 1;
        this.mChildAnimate = new Animate[64];
        this.mTmpRect = new Rect();
        this.mEditIndex = -1;
        init();
    }

    private void init() {
        setClickable(true);
        setOnLongClickListener(new OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Context c = getContext();
                if (c instanceof Launcher) {
                    OpenWizardSettings.showMainDialog((Launcher) c);
                    return true;
                }
                return false;
            }
        });
        this.mPaint = new Paint();
        Resources res = getResources();
        Configuration config = res.getConfiguration();
        int oldOrientation = -1;
        if (config.orientation != this.mOrientation) {
            oldOrientation = config.orientation;
            config.orientation = this.mOrientation;
            DisplayMetrics metrics = res.getDisplayMetrics();
            res.updateConfiguration(config, metrics);
        }
        this.mAppHeight = res.getDimensionPixelSize(R.dimen.menu_item_height);
        this.mVerticalSpace = res.getDimensionPixelSize(R.dimen.menu_item_vertical_space);
        this.mEditLeftOffset = res.getDimensionPixelSize(R.dimen.menu_edit_left_offset);
        this.mEditTopOffset = res.getDimensionPixelSize(R.dimen.menu_edit_top_offset);
        this.mDeleteIconTopOffset = res.getDimensionPixelSize(R.dimen.menu_item_top_space) + res.getDimensionPixelSize(R.dimen.menu_delete_icon_top_offset);
        this.mDeleteIconRightOffset = res.getDimensionPixelSize(R.dimen.menu_delete_icon_right_offset);
        this.mIconWidth = res.getDimensionPixelSize(R.dimen.menu_item_icon_width);
        this.mTopOffset = res.getDimensionPixelSize(R.dimen.menu_top_offset2);
        this.mLRPadding = res.getDimensionPixelSize(R.dimen.menu_lr_padding);
        setBackgroundResource(R.color.menu_background);
        if (oldOrientation != -1) {
            DisplayMetrics metrics2 = res.getDisplayMetrics();
            config.orientation = oldOrientation;
            res.updateConfiguration(config, metrics2);
        }
        for (int i = 0; i < 64; i++) {
            this.mChildAnimate[i] = new Animate();
        }
    }

    private int getCols() {
        android.content.SharedPreferences prefs = getContext().getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(OpenWizardSettings.KEY_GRID_COLUMNS, 4);
    }

    private int getRows() {
        android.content.SharedPreferences prefs = getContext().getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(OpenWizardSettings.KEY_GRID_ROWS, 4);
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = View.MeasureSpec.getSize(widthMeasureSpec);
        int height = View.MeasureSpec.getSize(heightMeasureSpec);
        int cols = getCols();
        int rows = getRows();

        int lrPadding = getResources().getDimensionPixelSize(R.dimen.menu_lr_padding);
        this.mAppWidth = (width - (lrPadding * 2)) / cols;
        this.mLRPadding = (width - (this.mAppWidth * cols)) / 2;

        int itemHeight = getResources().getDimensionPixelSize(R.dimen.menu_item_height);
        this.mAppHeight = itemHeight;

        int totalItemHeight = rows * itemHeight;
        int baseTopOffset = getResources().getDimensionPixelSize(R.dimen.menu_top_offset);
        int availableHeight = height - baseTopOffset;
        int extraVertical = availableHeight - totalItemHeight;
        if (extraVertical > 0) {
            this.mVerticalSpace = Math.min(extraVertical / Math.max(1, rows - 1), Math.round(12.0f * getResources().getDisplayMetrics().density));
            this.mTopOffset = baseTopOffset;
        } else {
            this.mVerticalSpace = 0;
            this.mTopOffset = baseTopOffset;
        }

        int width2 = this.mAppWidth;
        int height2 = this.mAppHeight;
        int widthMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(width2, 1073741824);
        int heightMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(height2, 1073741824);
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).measure(widthMeasureSpec2, heightMeasureSpec2);
        }
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int childLeft = this.mLRPadding;
        int childTop = this.mTopOffset;
        Rect r = this.mTmpRect;
        int count = getChildCount();
        int verticalSpace = this.mVerticalSpace;
        int cellCount = 0;
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() != 8) {
                int childWidth = child.getMeasuredWidth();
                int childHeight = child.getMeasuredHeight();
                child.getHitRect(r);
                if (!r.isEmpty() && this.mEnabledChildAnimation) {
                    r.set(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                    this.mChildAnimate[i].start(child, r, MenuManager.ITEM_ANIMATION_TIME);
                } else {
                    child.layout(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                }
                childLeft += childWidth;
                cellCount++;
                if (cellCount % getCols() == 0) {
                    childTop = childTop + childHeight + verticalSpace;
                    childLeft = this.mLRPadding;
                }
            }
        }
    }

    @Override // android.view.ViewGroup
    protected void setChildrenDrawingCacheEnabled(boolean enabled) {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View view = getChildAt(i);
            view.setDrawingCacheEnabled(enabled);
            view.buildDrawingCache(true);
        }
    }

    @Override // android.view.ViewGroup
    protected void setChildrenDrawnWithCacheEnabled(boolean enabled) {
        super.setChildrenDrawnWithCacheEnabled(enabled);
    }

    @Override // android.view.ViewGroup
    protected boolean drawChild(Canvas canvas, View view, long drawingTime) {
        if (this.mImage == null) {
            return super.drawChild(canvas, view, drawingTime);
        }
        if (this.mEditBg != null) {
            canvas.drawBitmap(this.mEditBg, view.getLeft() + this.mEditLeftOffset, view.getTop() + this.mEditTopOffset, this.mPaint);
        }
        boolean ret = super.drawChild(canvas, view, drawingTime);
        Object tag = view.getTag();
        if (tag != null && (tag instanceof ApplicationInfo)) {
            ApplicationInfo app = (ApplicationInfo) tag;
            if (!app.systemApp) {
                Bitmap bmp = this.mImage;
                canvas.drawBitmap(bmp, (view.getRight() - bmp.getWidth()) - (((view.getWidth() - this.mIconWidth) / 2) + this.mDeleteIconRightOffset), view.getTop() + this.mDeleteIconTopOffset, this.mPaint);
            }
        }
        return ret;
    }

    public void setEditIndex(int index) {
        this.mEditIndex = index;
    }

    public void setEnabledChildAnimation(boolean enabled) {
        this.mEnabledChildAnimation = enabled;
    }

    public void setBitmap(Bitmap img) {
        this.mImage = img;
    }

    public void setEditBg(Bitmap bmp) {
        this.mEditBg = bmp;
    }

    public int getChildWidth() {
        return this.mAppWidth;
    }

    public int getChildHeight() {
        return this.mAppHeight;
    }

    public int getLRPadding() {
        return this.mLRPadding;
    }

    void cellToPoint(int cell, int[] point) {
        int cols = getCols();
        int line = cell / cols;
        int num = cell % cols;
        point[0] = this.mLRPadding + (this.mAppWidth * num);
        point[1] = this.mTopOffset + ((this.mAppHeight + this.mVerticalSpace) * line);
    }

    void cellToPoint(View v, int[] point) {
        Rect r = new Rect();
        v.getHitRect(r);
        if (r.isEmpty()) {
            int cell = indexOfChild(v);
            cellToPoint(cell, point);
        } else {
            point[0] = r.left;
            point[1] = r.top;
        }
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public void requestChildFocus(View child, View focused) {
        super.requestChildFocus(child, focused);
        if (child != null) {
            Rect r = new Rect();
            child.getDrawingRect(r);
            requestRectangleOnScreen(r);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        View child;
        super.dispatchDraw(canvas);
        if (this.mEditBg != null && this.mEditIndex != -1 && (child = getChildAt(this.mEditIndex)) != null && child.getVisibility() != 0) {
            canvas.drawBitmap(this.mEditBg, child.getLeft() + this.mEditLeftOffset, child.getTop() + this.mEditTopOffset, this.mPaint);
        }
    }

    private class Animate implements Runnable {
        private Rect mRect = new Rect();
        private Scroller mScroller;
        private View mTargetView;

        Animate() {
            this.mScroller = new Scroller(AppMenu.this.getContext(), new DecelerateInterpolator());
        }

        public void start(View target, Rect nextRect, int duration) {
            stop();
            this.mTargetView = target;
            Rect r = this.mRect;
            target.getHitRect(r);
            this.mScroller.startScroll(r.left, r.top, nextRect.left - r.left, nextRect.top - r.top, duration);
            AppMenu.this.post(this);
        }

        public void stop() {
            AppMenu.this.removeCallbacks(this);
        }

        public boolean isEnd() {
            return !this.mScroller.computeScrollOffset();
        }

        @Override // java.lang.Runnable
        public void run() {
            Scroller scroller = this.mScroller;
            boolean more = scroller.computeScrollOffset();
            int x = scroller.getCurrX();
            int y = scroller.getCurrY();
            View target = this.mTargetView;
            if (more) {
                target.layout(x, y, target.getWidth() + x, target.getHeight() + y);
                AppMenu.this.invalidate();
                AppMenu.this.post(this);
            } else {
                target.layout(x, y, target.getWidth() + x, target.getHeight() + y);
                AppMenu.this.invalidate();
            }
        }
    }
}
