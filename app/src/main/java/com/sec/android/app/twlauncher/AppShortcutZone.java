package com.sec.android.app.twlauncher;

import android.content.ComponentName;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.Scroller;

/* JADX INFO: loaded from: classes.dex */
public class AppShortcutZone extends LinearLayout implements DragSource {
    private static final int ANIMATION_STATE_DONE = 3;
    private static final int ANIMATION_STATE_RUNNING = 2;
    private static final int ANIMATION_STATE_STARTING = 1;
    public static final int COLUMN_NUM = 4;
    private static final boolean DEBUG = false;
    private static final String LOG_TAG = "AppShortcutZone";
    private int mAnimationDuration;
    private float mAnimationFrom;
    private long mAnimationStartTime;
    private int mAnimationState;
    private float mAnimationTo;
    private Drawable mApplicationsDrawableEdit;
    private Drawable mApplicationsDrawableMenu;
    private Drawable mApplicationsDrawableNormal;
    private View mApplicationsView;
    private Drawable mBgDrawable;
    private Drawable mBgDrawable2;
    private Animate[] mChildAnimate;
    private int mChildHeight;
    private int mChildWidth;
    private Context mContext;
    private Bitmap mDeleteIcon;
    private int mDeleteIconRightOffset;
    private int mDeleteIconTopOffset;
    private DragController mDragger;
    private Bitmap mEditBg;
    private int mEditIndex;
    private int mEditLeftOffset;
    private int mEditLeftOffset2;
    private int mEditTopOffset;
    private boolean mEnabledChildAnimation;
    private boolean mEnabledDrawing;
    private int mIconWidth;
    private LayoutInflater mInflater;
    private boolean mIsDrawBg;
    private int mLRPadding;
    private Launcher mLauncher;
    private int mOldOrientation;
    private View.OnClickListener mOnClickListener;
    private View.OnLongClickListener mOnLongClickListener;
    private int mOrientation;
    private Paint mPaint;
    private Rect mTmpRect;
    private int mTopOffset;
    private View[] mVirtualView;

    public AppShortcutZone(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mAnimationState = 3;
        this.mEnabledDrawing = true;
        this.mVirtualView = new View[3];
        this.mOrientation = 1;
        this.mOldOrientation = -1;
        this.mChildAnimate = new Animate[3];
        this.mTmpRect = new Rect();
        this.mEditIndex = -1;
        this.mOnClickListener = new View.OnClickListener() { // from class: com.sec.android.app.twlauncher.AppShortcutZone.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Object tag = view.getTag();
                if (tag != null && (tag instanceof ApplicationInfo)) {
                    ApplicationInfo app = (ApplicationInfo) tag;
                    if (AppShortcutZone.this.mLauncher.getMenuManager().getMode() != 2) {
                        AppShortcutZone.this.mLauncher.startActivitySafely(app.intent);
                    } else if (!app.systemApp) {
                        AppShortcutZone.this.mLauncher.showDeleteApplication(app.intent.getComponent().getPackageName());
                    }
                }
            }
        };
        this.mOnLongClickListener = new View.OnLongClickListener() { // from class: com.sec.android.app.twlauncher.AppShortcutZone.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                if (!AppShortcutZone.this.mLauncher.getMenuManager().isOpened()) {
                    view.setHapticFeedbackEnabled(AppShortcutZone.DEBUG);
                    return true;
                }
                Object tag = view.getTag();
                if (tag != null && (tag instanceof ApplicationInfo)) {
                    ApplicationInfo app = (ApplicationInfo) tag;
                    if (AppShortcutZone.this.mLauncher.getMenuManager().getMode() == 2) {
                        AppShortcutZone.this.mDragger.startDrag(view, AppShortcutZone.this, app, 0);
                    } else {
                        AppShortcutZone.this.mDragger.startDrag(view, AppShortcutZone.this, app, 1);
                        AppShortcutZone.this.mLauncher.closeAllApplications();
                    }
                }
                return true;
            }
        };
        init(context);
    }

    private void init(Context context) {
        this.mContext = context;
        this.mInflater = LayoutInflater.from(this.mContext);
        this.mPaint = new Paint();
        Resources res = getResources();
        this.mOrientation = res.getConfiguration().orientation;
        this.mChildHeight = res.getDimensionPixelSize(R.dimen.menu_top_item_height);
        this.mChildWidth = res.getDimensionPixelSize(R.dimen.menu_top_item_width);
        this.mTopOffset = res.getDimensionPixelSize(R.dimen.menu_topapp_top_offset);
        this.mEditLeftOffset = res.getDimensionPixelSize(R.dimen.menu_edit_left_offset);
        this.mEditLeftOffset2 = res.getDimensionPixelSize(R.dimen.menu_edit_left_offset2);
        this.mEditTopOffset = res.getDimensionPixelSize(R.dimen.menu_edit_top_offset);
        this.mDeleteIconTopOffset = res.getDimensionPixelSize(R.dimen.menu_delete_icon_top_offset);
        this.mDeleteIconRightOffset = res.getDimensionPixelSize(R.dimen.menu_delete_icon_right_offset);
        this.mIconWidth = res.getDimensionPixelSize(R.dimen.menu_item_icon_width);
        this.mLRPadding = res.getDimensionPixelSize(R.dimen.menu_lr_padding);
        setClickable(true);
        this.mApplicationsDrawableNormal = res.getDrawable(R.drawable.mainmenu_icon_application);
        this.mApplicationsDrawableMenu = res.getDrawable(R.drawable.mainmenu_icon_home);
        this.mApplicationsDrawableEdit = this.mApplicationsDrawableMenu;
        for (int i = 0; i < 3; i++) {
            this.mVirtualView[i] = new View(context);
        }
        this.mBgDrawable = res.getDrawable(R.drawable.application_shortcut_zone_background);
        this.mBgDrawable2 = res.getDrawable(R.drawable.homescreen_menu_mainmenu_bg);
        initApplicationsView();
        setDrawingCacheEnabled(true);
        buildDrawingCache(true);
        for (int i2 = 0; i2 < 3; i2++) {
            this.mChildAnimate[i2] = new Animate();
        }
    }

    private void initApplicationsView() {
        View itemView = this.mInflater.inflate(R.layout.application_boxed_top, this, DEBUG);
        MenuItemView view = (MenuItemView) itemView;
        view.setImageDrawable(this.mApplicationsDrawableNormal);
        view.setText(getContext().getResources().getString(R.string.group_applications));
        int paddingTop = itemView.getPaddingTop();
        int paddingLeft = itemView.getPaddingLeft();
        int paddingBottom = itemView.getPaddingBottom();
        int paddingRight = itemView.getPaddingRight();
        view.setBackgroundResource(R.drawable.grid_selector2);
        view.setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom);
        view.setFocusable(true);
        view.setOnClickListener(new View.OnClickListener() { // from class: com.sec.android.app.twlauncher.AppShortcutZone.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MenuManager mm = AppShortcutZone.this.mLauncher.getMenuManager();
                if (mm.isOpened()) {
                    if (mm.getMode() == 2) {
                        AppShortcutZone.this.mLauncher.menusave();
                        mm.setMode(0);
                        return;
                    } else {
                        mm.animateClose();
                        return;
                    }
                }
                mm.animateOpen();
            }
        });
        this.mApplicationsView = view;
        for (int i = 0; i < 3; i++) {
            addView(this.mVirtualView[i]);
        }
        addView(this.mApplicationsView);
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = View.MeasureSpec.getSize(widthMeasureSpec);
        int height = View.MeasureSpec.getSize(heightMeasureSpec);
        int count = getChildCount();
        int orientation = getOrientation();
        if (orientation == 0) {
            this.mChildWidth = (width - (this.mLRPadding * 2)) / 4;
        } else {
            this.mChildHeight = (height / 4) - this.mTopOffset;
        }
        int widthMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(this.mChildWidth, 1073741824);
        int heightMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(this.mChildHeight, 1073741824);
        for (int i = 0; i < count; i++) {
            getChildAt(i).measure(widthMeasureSpec2, heightMeasureSpec2);
        }
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int orientation = getOrientation();
        int count = getChildCount();
        int childLeft = this.mLRPadding;
        int childTop = this.mTopOffset;
        int childTopMargin = 0;
        if (orientation != 0) {
            childLeft = 0;
            childTop = this.mTopOffset;
            childTopMargin = this.mTopOffset;
        }
        Rect r = this.mTmpRect;
        if (orientation == 0) {
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                int childWidth = child.getMeasuredWidth();
                int childHeight = child.getMeasuredHeight();
                child.getHitRect(r);
                if (child.getVisibility() == 0 && child.getTag() != null && !r.isEmpty() && this.mEnabledChildAnimation) {
                    r.set(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                    this.mChildAnimate[i].start(child, r);
                } else {
                    child.layout(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                }
                childLeft += childWidth;
            }
            return;
        }
        for (int i2 = count - 1; i2 >= 0; i2--) {
            View child2 = getChildAt(i2);
            int childWidth2 = child2.getMeasuredWidth();
            int childHeight2 = child2.getMeasuredHeight();
            child2.getHitRect(r);
            if (child2.getVisibility() == 0 && child2.getTag() != null && !r.isEmpty() && this.mEnabledChildAnimation) {
                r.set(childLeft, childTop, childLeft + childWidth2, childTop + childHeight2);
                this.mChildAnimate[i2].start(child2, r);
            } else {
                child2.layout(childLeft, childTop, childLeft + childWidth2, childTop + childHeight2);
            }
            childTop += childHeight2 + childTopMargin;
        }
    }

    @Override // android.view.ViewGroup
    protected boolean drawChild(Canvas canvas, View view, long drawingTime) {
        if (this.mDeleteIcon != null) {
            if (this.mEditBg != null && view.getTag() != null) {
                if (getOrientation() != 0) {
                    canvas.drawBitmap(this.mEditBg, view.getLeft() + this.mEditLeftOffset2, view.getTop() + this.mEditTopOffset + 1, this.mPaint);
                } else {
                    canvas.drawBitmap(this.mEditBg, view.getLeft() + this.mEditLeftOffset, (view.getTop() - this.mTopOffset) + 1, this.mPaint);
                }
            }
            boolean ret = super.drawChild(canvas, view, drawingTime);
            Object tag = view.getTag();
            if (tag != null && (tag instanceof ApplicationInfo)) {
                ApplicationInfo app = (ApplicationInfo) tag;
                if (!app.systemApp) {
                    int childTopMargin = getOrientation() != 0 ? this.mTopOffset : 0;
                    canvas.drawBitmap(this.mDeleteIcon, (view.getRight() - this.mDeleteIcon.getWidth()) - (((view.getWidth() - this.mIconWidth) / 2) + this.mDeleteIconRightOffset), (view.getTop() + this.mDeleteIconTopOffset) - childTopMargin, this.mPaint);
                }
            }
            return ret;
        }
        return super.drawChild(canvas, view, drawingTime);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        View child;
        if (this.mEnabledDrawing) {
            this.mBgDrawable.setBounds(0, 0, getWidth(), getHeight());
            this.mBgDrawable2.setBounds(0, 0, getWidth(), getHeight());
            if (this.mAnimationState == 1) {
                this.mAnimationStartTime = SystemClock.uptimeMillis();
                this.mAnimationState = 2;
            }
            if (this.mAnimationState == 2) {
                float normalized = (SystemClock.uptimeMillis() - this.mAnimationStartTime) / this.mAnimationDuration;
                if (normalized >= 1.0f) {
                    this.mAnimationState = 3;
                }
                float value = this.mAnimationFrom + ((this.mAnimationTo - this.mAnimationFrom) * Math.min(normalized, 1.0f));
                this.mBgDrawable.setAlpha((int) (255.0f * value));
                this.mBgDrawable.draw(canvas);
                if (this.mAnimationState != 3) {
                    postInvalidate();
                }
            } else if (this.mIsDrawBg) {
                this.mBgDrawable.setAlpha(255);
                this.mBgDrawable.draw(canvas);
            }
            this.mBgDrawable2.draw(canvas);
            super.dispatchDraw(canvas);
            if (this.mEditBg != null && this.mEditIndex != -1 && (child = getChildAt(this.mEditIndex)) != null && child.getTag() != null && child.getVisibility() != 0) {
                if (getOrientation() != 0) {
                    canvas.drawBitmap(this.mEditBg, child.getLeft() + this.mEditLeftOffset2, child.getTop() + this.mEditTopOffset + 1, this.mPaint);
                } else {
                    canvas.drawBitmap(this.mEditBg, child.getLeft() + this.mEditLeftOffset, (child.getTop() - this.mTopOffset) + 1, this.mPaint);
                }
            }
        }
    }

    public void loadApplications() {
        Cursor c = LauncherModel.loadTopAppToDatabase(getContext());
        if (c != null) {
            int count = c.getCount();
            c.moveToFirst();
            Launcher.getModel().dropTopApplicationCache();
            for (int i = 0; i < count; i++) {
                String strCName = c.getString(1);
                ApplicationInfo info = Launcher.getModel().initTopApp(getContext(), ComponentName.unflattenFromString(strCName));
                if (info != null) {
                    int topnum = c.getInt(2);
                    info.topNum = topnum;
                    info.editTopNum = topnum;
                    View item = makeItemView(info);
                    int index = i;
                    if (topnum >= 0 && topnum < 3) {
                        index = topnum;
                    }
                    removeViewAt(index);
                    addView(item, index);
                }
                c.moveToNext();
            }
            c.close();
        }
    }

    public void updateApplications() {
        clearApplications();
        loadApplications();
    }

    public void clearApplications() {
        removeAllViews();
        for (int i = 0; i < 3; i++) {
            addView(this.mVirtualView[i]);
        }
        addView(this.mApplicationsView);
    }

    public void updateApplication(ApplicationInfo info, int num) {
        View child;
        if (info != null && (child = getChildAt(num)) != null && num < 3) {
            Object tag = child.getTag();
            boolean update = true;
            if (tag != null) {
                ApplicationInfo orgInfo = (ApplicationInfo) tag;
                if (orgInfo == info) {
                    update = DEBUG;
                }
            }
            if (update) {
                addItem(makeItemView(info), num);
            }
        }
    }

    public View makeItemView(ApplicationInfo info) {
        Resources res = getResources();
        Configuration config = res.getConfiguration();
        if (config.orientation != this.mOrientation) {
            this.mOldOrientation = config.orientation;
            config.orientation = this.mOrientation;
            DisplayMetrics metrics = res.getDisplayMetrics();
            res.updateConfiguration(config, metrics);
        }
        View itemView = this.mInflater.inflate(R.layout.application_boxed_top, this, DEBUG);
        if (!info.filtered) {
            info.icon = Utilities.createIconThumbnail(info.icon, getContext());
            info.filtered = true;
        }
        MenuItemView view = (MenuItemView) itemView;
        view.setImageDrawable(info.icon);
        view.setText(info.title);
        view.setFocusable(true);
        view.setOnClickListener(this.mOnClickListener);
        view.setOnLongClickListener(this.mOnLongClickListener);
        view.setTag(info);
        if (this.mOldOrientation != -1) {
            DisplayMetrics metrics2 = res.getDisplayMetrics();
            config.orientation = this.mOldOrientation;
            res.updateConfiguration(config, metrics2);
            this.mOldOrientation = -1;
        }
        return view;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (this.mLauncher.isAddWidgetState()) {
            return true;
        }
        return DEBUG;
    }

    void setLauncher(Launcher launcher) {
        this.mLauncher = launcher;
    }

    @Override // com.sec.android.app.twlauncher.DragSource
    public void onDropCompleted(View target, boolean success) {
    }

    public void setDragger(DragController dragger) {
        this.mDragger = dragger;
    }

    int getIndexOfCell(int x, int y) {
        int cell;
        Rect r = new Rect();
        getHitRect(r);
        if (r.contains(x, y)) {
            int x2 = (x - r.left) - this.mLRPadding;
            int y2 = y - r.top;
            int count = getChildCount();
            if (getOrientation() == 0) {
                cell = x2 < 0 ? 0 : x2 / this.mChildWidth;
            } else {
                int cell2 = y2 / (this.mChildHeight + this.mTopOffset);
                cell = (count - 1) - cell2;
            }
            if (cell >= count - 1) {
                cell = -1;
            }
            return cell;
        }
        return -1;
    }

    void changeItem(View v, int index) {
        View child = getChildAt(index);
        if (child != null) {
            if (child.getTag() != null) {
                int oldIndex = removeItem(v);
                removeItem(child);
                addItem(child, oldIndex);
                addItem(v, index);
                return;
            }
            removeItem(v);
            addItem(v, index);
        }
    }

    View addItem(View v, int index) {
        View child = getChildAt(index);
        removeViewAt(index);
        addView(v, index);
        Object tag = v.getTag();
        if (tag != null) {
            ApplicationInfo app = (ApplicationInfo) tag;
            app.editTopNum = index;
            app.editPageNum = LauncherModel.DEFAULT_NUMBER;
            app.editCellNum = LauncherModel.DEFAULT_NUMBER;
        }
        return child;
    }

    int removeItem(View v) {
        int count = getChildCount();
        int index = -1;
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child == v) {
                index = i;
                break;
            }
        }
        if (index != -1) {
            removeViewAt(index);
            addView(this.mVirtualView[index], index);
        }
        return index;
    }

    public void setEditIndex(int index) {
        this.mEditIndex = index;
    }

    public void setEnabledChildAnimation(boolean enabled) {
        this.mEnabledChildAnimation = enabled;
    }

    public void setBitmap(Bitmap img) {
        this.mDeleteIcon = img;
    }

    public void setEditBg(Bitmap bmp) {
        this.mEditBg = bmp;
    }

    public void setEnabledDrawing(boolean enabled) {
        this.mEnabledDrawing = enabled;
    }

    public View getApplicationsView() {
        return this.mApplicationsView;
    }

    public void drawBg(boolean draw, boolean animation) {
        this.mIsDrawBg = draw;
        if (animation) {
            this.mAnimationDuration = MenuManager.ANIMATION_TIME;
            if (this.mIsDrawBg) {
                this.mAnimationState = 1;
                this.mAnimationFrom = 0.0f;
                this.mAnimationTo = 1.0f;
            } else {
                this.mAnimationState = 1;
                this.mAnimationFrom = 1.0f;
                this.mAnimationTo = 0.0f;
            }
        } else {
            this.mAnimationState = 3;
        }
        invalidate();
    }

    public void changeApplicationsIcon() {
        MenuManager mm = this.mLauncher.getMenuManager();
        MenuItemView view = (MenuItemView) this.mApplicationsView;
        if (!mm.isOpened()) {
            view.setImageDrawable(this.mApplicationsDrawableNormal);
            view.setText(getContext().getResources().getString(R.string.group_applications));
        } else if (mm.getMode() != 2) {
            view.setImageDrawable(this.mApplicationsDrawableMenu);
            view.setText(getContext().getResources().getString(R.string.homescreenedit_home));
        } else {
            view.setImageDrawable(this.mApplicationsDrawableEdit);
            view.setText(getContext().getResources().getString(R.string.homescreenedit_home));
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchUnhandledMove(View focused, int direction) {
        if (this.mLauncher != null) {
            MenuManager mm = this.mLauncher.getMenuManager();
            if (mm.isOpened()) {
                int childCount = mm.getChildCount();
                if (childCount > 1) {
                    if (direction == 17) {
                        if (mm.getWhichScreen() == 0) {
                            mm.snapToScreen(-1);
                        }
                        return true;
                    }
                    if (direction == 66) {
                        if (mm.getWhichScreen() == childCount - 1) {
                            mm.snapToScreen(childCount);
                        }
                        return true;
                    }
                }
            } else if (!this.mLauncher.isWorkspaceLocked()) {
                Workspace w = this.mLauncher.getWorkspace();
                if (direction == 17) {
                    if (w.getCurrentScreen() > 0) {
                        w.snapToScreen(w.getCurrentScreen() - 1);
                        return true;
                    }
                } else if (direction == 66 && w.getCurrentScreen() < w.getChildCount() - 1) {
                    w.snapToScreen(w.getCurrentScreen() + 1);
                    return true;
                }
            }
        }
        return super.dispatchUnhandledMove(focused, direction);
    }

    private class Animate implements Runnable {
        private Rect mRect = new Rect();
        private Scroller mScroller;
        private View mTargetView;

        Animate() {
            this.mScroller = new Scroller(AppShortcutZone.this.getContext(), new DecelerateInterpolator());
        }

        public void start(View target, Rect nextRect) {
            stop();
            this.mTargetView = target;
            Rect r = this.mRect;
            target.getHitRect(r);
            this.mScroller.startScroll(r.left, r.top, nextRect.left - r.left, nextRect.top - r.top, MenuManager.ITEM_ANIMATION_TIME);
            AppShortcutZone.this.post(this);
        }

        public void stop() {
            AppShortcutZone.this.removeCallbacks(this);
        }

        public boolean isEnd() {
            if (this.mScroller.computeScrollOffset()) {
                return AppShortcutZone.DEBUG;
            }
            return true;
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
                AppShortcutZone.this.invalidate();
                AppShortcutZone.this.post(this);
            } else {
                target.layout(x, y, target.getWidth() + x, target.getHeight() + y);
                AppShortcutZone.this.invalidate();
            }
        }
    }
}
