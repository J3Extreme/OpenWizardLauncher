package com.sec.android.app.twlauncher;

import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.AbsSavedState;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.Scroller;
import android.widget.TextView;
import java.lang.reflect.Array;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class Workspace extends ViewGroup implements DragScroller, DragSource, DropTarget {
    private static final boolean DEBUG_TOUCH = false;
    private static final int INVALID_SCREEN = -1;
    private static final boolean SCROLL_DOWN = true;
    private static final int SCROLL_DURATION = 300;
    private static final int SCROLL_RESTART_DURATION = 1000;
    private static final int TOUCH_STATE_NO_SCROLLING = 2;
    private static final int TOUCH_STATE_REST = 0;
    private static final int TOUCH_STATE_SCROLLING = 1;
    private int SNAP_VELOCITY;
    private boolean mAllowLongPress;
    private Runnable mAutoScrollRunnable;
    private int mChildTopOffset;
    final Rect mClipBounds;
    private int mCurrentScreen;
    private int mDefaultScreen;
    private float mDownX;
    private CellLayout.CellInfo mDragInfo;
    private DragController mDragger;
    final Rect mDrawerBounds;
    int mDrawerContentHeight;
    int mDrawerContentWidth;
    private boolean mEnablePageIndicatorShowHide;
    private int mEndScreen;
    private boolean mExistWidgetSpace;
    private boolean mFirstLayout;
    private boolean mIgnoreRestore;
    private boolean mIsAutoScrolling;
    private boolean mIsSingleTap;
    private float mLastMotionX;
    private float mLastMotionY;
    private Launcher mLauncher;
    private boolean mLocked;
    private View.OnLongClickListener mLongClickListener;
    private int mMaximumVelocity;
    private int mNextScreen;
    private PageIndicator mPageIndicator;
    private int mPageIndicatorGap;
    private Drawable mPageIndicatorLarge;
    private int mPageIndicatorLeft;
    private Drawable mPageIndicatorMiddle;
    private Drawable mPageIndicatorSmall;
    private int mPageIndicatorTop;
    private int mScrollDirection;
    private Scroller mScroller;
    private int mStartScreen;
    private int[] mTargetCell;
    private int[] mTempCell;
    private int[] mTempEstimate;
    private int mTextSize;
    private int mTouchSlop;
    private int mTouchState;
    private int mTouchedPageIndicatorIndex;
    private CellLayout.CellInfo mVacantCache;
    private VelocityTracker mVelocityTracker;
    private final WallpaperManager mWallpaperManager;

    static /* synthetic */ int access$308(Workspace x0) {
        int i = x0.mScrollDirection;
        x0.mScrollDirection = i + 1;
        return i;
    }

    static /* synthetic */ int access$310(Workspace x0) {
        int i = x0.mScrollDirection;
        x0.mScrollDirection = i - 1;
        return i;
    }

    public Workspace(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public Workspace(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.SNAP_VELOCITY = 200;
        this.mFirstLayout = SCROLL_DOWN;
        this.mNextScreen = -1;
        this.mTargetCell = null;
        this.mTouchState = 0;
        this.mVacantCache = null;
        this.mTempCell = new int[2];
        this.mTempEstimate = new int[2];
        this.mDrawerBounds = new Rect();
        this.mClipBounds = new Rect();
        this.mStartScreen = -1;
        this.mEndScreen = -1;
        this.mScrollDirection = 0;
        this.mAutoScrollRunnable = new Runnable() { // from class: com.sec.android.app.twlauncher.Workspace.1
            @Override // java.lang.Runnable
            public void run() {
                int nextScreen;
                int nextScreen2 = Workspace.this.mCurrentScreen;
                if (Workspace.this.mEndScreen != -1) {
                    if (Workspace.this.mScrollDirection <= 0) {
                        if (Workspace.this.mScrollDirection >= 0) {
                            Workspace.this.mTouchState = 0;
                            Workspace.this.mIsAutoScrolling = Workspace.DEBUG_TOUCH;
                            return;
                        } else {
                            nextScreen = nextScreen2 - 1;
                            Workspace.access$308(Workspace.this);
                        }
                    } else {
                        nextScreen = nextScreen2 + 1;
                        Workspace.access$310(Workspace.this);
                    }
                } else {
                    nextScreen = nextScreen2 + 1;
                }
                if (nextScreen > Workspace.this.getChildCount() - 1 || nextScreen < 0) {
                    Workspace.this.mIsAutoScrolling = Workspace.DEBUG_TOUCH;
                } else {
                    Workspace.this.snapToScreen(nextScreen, 300);
                    Workspace.this.postDelayed(this, 1000L);
                }
            }
        };
        this.mWallpaperManager = WallpaperManager.getInstance(context);
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.Workspace, defStyle, 0);
        this.mDefaultScreen = a.getInt(R.styleable.Workspace_defaultScreen, 1);
        a.recycle();
        initWorkspace();
    }

    private void initWorkspace() {
        this.mScroller = new Scroller(getContext());
        this.mCurrentScreen = this.mDefaultScreen;
        Launcher.setScreen(this.mCurrentScreen);
        ViewConfiguration configuration = ViewConfiguration.get(getContext());
        this.mTouchSlop = configuration.getScaledTouchSlop();
        this.mMaximumVelocity = configuration.getScaledMaximumFlingVelocity();
        this.SNAP_VELOCITY = configuration.getScaledMinimumFlingVelocity() * 6;
        Resources res = getResources();
        this.mPageIndicatorSmall = res.getDrawable(R.drawable.homescreen_menu_page_focus_small);
        this.mPageIndicatorMiddle = res.getDrawable(R.drawable.homescreen_menu_page_focus_middle);
        this.mPageIndicatorLarge = res.getDrawable(R.drawable.homescreen_menu_page_focus_large);
        this.mPageIndicatorTop = res.getDimensionPixelSize(R.dimen.workspace_pageindicator_top);
        this.mPageIndicatorGap = res.getDimensionPixelSize(R.dimen.pageindicator_gap);
        this.mChildTopOffset = res.getDimensionPixelSize(R.dimen.cell_top);
        this.mPageIndicatorSmall.setBounds(0, 0, this.mPageIndicatorSmall.getIntrinsicWidth(), this.mPageIndicatorSmall.getIntrinsicHeight());
        this.mPageIndicatorMiddle.setBounds(0, 0, this.mPageIndicatorMiddle.getIntrinsicWidth(), this.mPageIndicatorMiddle.getIntrinsicHeight());
        this.mPageIndicatorLarge.setBounds(0, 0, this.mPageIndicatorLarge.getIntrinsicWidth(), this.mPageIndicatorLarge.getIntrinsicHeight());
        this.mTextSize = res.getDimensionPixelSize(R.dimen.pageindicator_fontsize);
        this.mEnablePageIndicatorShowHide = res.getBoolean(R.bool.pageindicator_showhide_enable);
    }

    @Override // android.view.ViewGroup
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        if (!(child instanceof CellLayout)) {
            throw new IllegalArgumentException("A Workspace can only have CellLayout children.");
        }
        super.addView(child, index, params);
    }

    @Override // android.view.ViewGroup
    public void addView(View child) {
        if (!(child instanceof CellLayout)) {
            throw new IllegalArgumentException("A Workspace can only have CellLayout children.");
        }
        super.addView(child);
    }

    @Override // android.view.ViewGroup
    public void addView(View child, int index) {
        if (!(child instanceof CellLayout)) {
            throw new IllegalArgumentException("A Workspace can only have CellLayout children.");
        }
        super.addView(child, index);
    }

    @Override // android.view.ViewGroup
    public void addView(View child, int width, int height) {
        if (!(child instanceof CellLayout)) {
            throw new IllegalArgumentException("A Workspace can only have CellLayout children.");
        }
        super.addView(child, width, height);
    }

    @Override // android.view.ViewGroup, android.view.ViewManager
    public void addView(View child, ViewGroup.LayoutParams params) {
        if (!(child instanceof CellLayout)) {
            throw new IllegalArgumentException("A Workspace can only have CellLayout children.");
        }
        super.addView(child, params);
    }

    Folder getOpenFolder(int screen) {
        CellLayout currentScreen = (CellLayout) getChildAt(screen);
        if (currentScreen == null) {
            return null;
        }
        int count = currentScreen.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = currentScreen.getChildAt(i);
            CellLayout.LayoutParams lp = (CellLayout.LayoutParams) child.getLayoutParams();
            if (lp.cellHSpan == 4 && lp.cellVSpan == 4 && (child instanceof Folder)) {
                return (Folder) child;
            }
        }
        return null;
    }

    Folder getOpenFolder() {
        CellLayout currentScreen;
        int index = this.mScroller.isFinished() ? this.mCurrentScreen : this.mNextScreen;
        if (index == -1) {
            currentScreen = (CellLayout) getChildAt(this.mCurrentScreen);
        } else {
            currentScreen = (CellLayout) getChildAt(index);
        }
        if (currentScreen == null) {
            return null;
        }
        int count = currentScreen.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = currentScreen.getChildAt(i);
            CellLayout.LayoutParams lp = (CellLayout.LayoutParams) child.getLayoutParams();
            if (lp.cellHSpan == 4 && lp.cellVSpan == 4 && (child instanceof Folder)) {
                return (Folder) child;
            }
        }
        return null;
    }

    ArrayList<Folder> getOpenFolders() {
        int screens = getChildCount();
        ArrayList<Folder> folders = new ArrayList<>(screens);
        for (int screen = 0; screen < screens; screen++) {
            CellLayout currentScreen = (CellLayout) getChildAt(screen);
            int count = currentScreen.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = currentScreen.getChildAt(i);
                CellLayout.LayoutParams lp = (CellLayout.LayoutParams) child.getLayoutParams();
                if (lp.cellHSpan == 4 && lp.cellVSpan == 4 && (child instanceof Folder)) {
                    folders.add((Folder) child);
                    break;
                }
            }
        }
        return folders;
    }

    boolean isDefaultScreenShowing() {
        return this.mCurrentScreen == this.mDefaultScreen ? SCROLL_DOWN : DEBUG_TOUCH;
    }

    int getCurrentScreen() {
        return this.mCurrentScreen;
    }

    void setCurrentScreen(int currentScreen) {
        clearVacantCache();
        this.mCurrentScreen = Math.max(0, Math.min(currentScreen, getChildCount() - 1));
        scrollTo(this.mCurrentScreen * getWidth(), 0);
        invalidate();
    }

    void addInCurrentScreen(View child, int x, int y, int spanX, int spanY) {
        addInScreen(child, this.mCurrentScreen, x, y, spanX, spanY, DEBUG_TOUCH);
    }

    void addInCurrentScreen(View child, int x, int y, int spanX, int spanY, boolean insert) {
        addInScreen(child, this.mCurrentScreen, x, y, spanX, spanY, insert);
    }

    void addInScreen(View child, int screen, int x, int y, int spanX, int spanY) {
        addInScreen(child, screen, x, y, spanX, spanY, DEBUG_TOUCH);
    }

    void addInScreen(View child, int screen, int x, int y, int spanX, int spanY, boolean insert) {
        if (screen < 0 || screen >= getChildCount()) {
            throw new IllegalStateException("The screen must be >= 0 and < " + getChildCount());
        }
        clearVacantCache();
        CellLayout group = (CellLayout) getChildAt(screen);
        CellLayout.LayoutParams lp = null;
        if (child.getLayoutParams() != null && (child.getLayoutParams() instanceof CellLayout.LayoutParams)) {
            lp = (CellLayout.LayoutParams) child.getLayoutParams();
        }
        if (lp == null) {
            lp = new CellLayout.LayoutParams(x, y, spanX, spanY);
        } else {
            lp.cellX = x;
            lp.cellY = y;
            lp.cellHSpan = spanX;
            lp.cellVSpan = spanY;
        }
        group.addView(child, insert ? 0 : -1, lp);
        if (!(child instanceof Folder)) {
            child.setOnLongClickListener(this.mLongClickListener);
        }
        Folder folder = getOpenFolder(screen);
        if (folder != null) {
            folder.bringToFront();
        }
    }

    void addWidget(View view, Widget widget, boolean insert) {
        addInScreen(view, widget.screen, widget.cellX, widget.cellY, widget.spanX, widget.spanY, insert);
    }

    CellLayout.CellInfo findAllVacantCells(boolean[] occupied) {
        CellLayout group = (CellLayout) getChildAt(this.mCurrentScreen);
        if (group != null) {
            return group.findAllVacantCells(occupied, null);
        }
        return null;
    }

    CellLayout.CellInfo findAllVacantCellsFromModel() {
        CellLayout group = (CellLayout) getChildAt(this.mCurrentScreen);
        if (group == null) {
            return null;
        }
        int countX = group.getCountX();
        int countY = group.getCountY();
        boolean[][] occupied = new boolean[countX][countY];
        Launcher.getModel().findAllOccupiedCells(occupied, countX, countY, this.mCurrentScreen);
        return group.findAllVacantCellsFromOccupied(occupied, countX, countY);
    }

    private void clearVacantCache() {
        if (this.mVacantCache != null) {
            this.mVacantCache.clearVacantCells();
            this.mVacantCache = null;
        }
    }

    public void setGridSize(int cols, int rows) {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child instanceof CellLayout) {
                ((CellLayout) child).setGridSize(cols, rows);
            }
        }
    }

    public void setInfiniteLoop(boolean loop) {
        invalidate();
    }

    public void setWallpaperPanning(boolean panning) {
        updateWallpaperOffset();
    }

    public void setHideLabels(boolean hide) {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child instanceof CellLayout) {
                CellLayout cellLayout = (CellLayout) child;
                int cellCount = cellLayout.getChildCount();
                for (int j = 0; j < cellCount; j++) {
                    View item = cellLayout.getChildAt(j);
                    if (item instanceof BubbleTextView) {
                        ((BubbleTextView) item).setHideLabels(hide);
                    }
                }
            }
        }
        invalidate();
    }

    @Override // android.view.View
    public void setOnLongClickListener(View.OnLongClickListener l) {
        this.mLongClickListener = l;
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).setOnLongClickListener(l);
        }
    }

    private void updateWallpaperOffset() {
        updateWallpaperOffset((getChildCount() - 1) * getWidth());
    }

    private void updateWallpaperOffset(int scrollRange) {
        android.content.SharedPreferences prefs = getContext().getSharedPreferences(OpenWizardSettings.PREF_NAME, android.content.Context.MODE_PRIVATE);
        boolean wallpaperPanning = prefs.getBoolean(OpenWizardSettings.KEY_FLAG_WALLPAPER_PANNING, true);
        if (!wallpaperPanning) {
            this.mWallpaperManager.setWallpaperOffsets(getWindowToken(), 0.5f, 0.0f);
            return;
        }
        float xStep = 1.0f / (getChildCount() - 1);
        this.mWallpaperManager.setWallpaperOffsetSteps(xStep == 0.0f ? 1.0f : xStep, 0.0f);
        int count = getChildCount();
        int scrollX = getScrollX();
        int availableToScroll = ((count - 1) * getMeasuredWidth()) - scrollX;
        if (scrollX < 0) {
            scrollX = 0;
        } else if (availableToScroll <= 0) {
            scrollX = (count - 1) * getMeasuredWidth();
        }
        if (scrollRange == 0) {
            this.mWallpaperManager.setWallpaperOffsets(getWindowToken(), 0.5f, 0.0f);
        } else {
            this.mWallpaperManager.setWallpaperOffsets(getWindowToken(), scrollX / scrollRange, 0.0f);
        }
    }

    @Override // android.view.View
    public void computeScroll() {
        if (this.mScroller.computeScrollOffset()) {
            scrollTo(this.mScroller.getCurrX(), this.mScroller.getCurrY());
            updateWallpaperOffset();
            postInvalidate();
            return;
        }
        if (this.mNextScreen != -1) {
            this.mCurrentScreen = Math.max(0, Math.min(this.mNextScreen, getChildCount() - 1));
            int count = getChildCount();
            if (count >= 2) {
                this.mCurrentScreen = getWhichScreen();
            }
            Launcher.setScreen(this.mCurrentScreen);
            this.mLauncher.saveScreenInfo();
            this.mNextScreen = -1;
            clearChildrenCache();
            if (this.mTouchState != 1) {
                if (this.mLauncher.isAddWidgetState()) {
                    this.mExistWidgetSpace = this.mLauncher.checkWidgetSpace(this.mCurrentScreen);
                } else {
                    resumeScreen(this.mCurrentScreen);
                }
                if (this.mPageIndicator != null) {
                    this.mPageIndicator.hide();
                }
            } else if (this.mLauncher.isAddWidgetState() && this.mIsAutoScrolling) {
                this.mExistWidgetSpace = this.mLauncher.checkWidgetSpace(this.mCurrentScreen);
            }
            postInvalidate();
        }
    }

    @Override // android.view.View
    public boolean isOpaque() {
        return DEBUG_TOUCH;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        if (!this.mLauncher.getMenuManager().isOpened()) {
            int childCount = getChildCount();
            boolean fastDraw = this.mTouchState != 1 && this.mNextScreen == -1;
            if (fastDraw) {
                drawChild(canvas, getChildAt(this.mCurrentScreen), getDrawingTime());
            } else {
                int diff = this.mCurrentScreen - this.mNextScreen;
                long drawingTime = getDrawingTime();
                if (this.mNextScreen >= 0 && this.mNextScreen < getChildCount() && Math.abs(diff) == 1) {
                    if (diff > 0) {
                        if (this.mCurrentScreen < childCount - 1) {
                            drawChild(canvas, getChildAt(this.mCurrentScreen + 1), drawingTime);
                        }
                    } else if (this.mCurrentScreen > 0) {
                        drawChild(canvas, getChildAt(this.mCurrentScreen - 1), drawingTime);
                    }
                    drawChild(canvas, getChildAt(this.mCurrentScreen), drawingTime);
                    drawChild(canvas, getChildAt(this.mNextScreen), drawingTime);
                } else {
                    int count = getChildCount();
                    for (int i = 0; i < count; i++) {
                        drawChild(canvas, getChildAt(i), drawingTime);
                    }
                }
            }
            drawPageIndicator(canvas);
            if (0 != 0) {
                canvas.restore();
            }
        }
    }

    void initAddWidget() {
        this.mExistWidgetSpace = DEBUG_TOUCH;
    }

    private void initPageIndicator() {
        if (this.mPageIndicator == null) {
            this.mPageIndicator = new PageIndicator();
        }
        int pageCount = getChildCount();
        int indicatorWidth = this.mPageIndicatorLarge.getIntrinsicWidth();
        PageIndicator indicator = this.mPageIndicator;
        indicator.setPageDrawable(this.mPageIndicatorLarge);
        indicator.setPageCount(pageCount);
        indicator.setGap(this.mPageIndicatorGap);
        indicator.setTextSize(this.mTextSize);
        if (this.mEnablePageIndicatorShowHide) {
            indicator.enableShowHide(SCROLL_DOWN);
        } else {
            indicator.enableShowHide(DEBUG_TOUCH);
        }
        int indicatorTotalWidth = (indicatorWidth * pageCount) + (this.mPageIndicatorGap * (pageCount > 0 ? pageCount - 1 : 0));
        this.mPageIndicatorLeft = (getWidth() - indicatorTotalWidth) / 2;
    }

    private void drawPageIndicator(Canvas canvas) {
        int updatedScreen = getWhichScreen();
        PageIndicator indicator = this.mPageIndicator;
        if (indicator != null) {
            indicator.setCurrentPage(updatedScreen);
            indicator.setOffset(this.mPageIndicatorLeft + getScrollX(), this.mPageIndicatorTop);
            boolean redraw = indicator.draw(canvas);
            if (redraw) {
                postInvalidate();
            }
        }
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = View.MeasureSpec.getSize(widthMeasureSpec);
        int widthMode = View.MeasureSpec.getMode(widthMeasureSpec);
        if (widthMode != 1073741824) {
            throw new IllegalStateException("Workspace can only be used in EXACTLY mode.");
        }
        int heightMode = View.MeasureSpec.getMode(heightMeasureSpec);
        if (heightMode != 1073741824) {
            throw new IllegalStateException("Workspace can only be used in EXACTLY mode.");
        }
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).measure(widthMeasureSpec, heightMeasureSpec);
        }
        if (this.mTouchState == 0 && this.mScroller.isFinished() && this.mNextScreen == -1) {
            scrollTo(this.mCurrentScreen * width, 0);
            updateWallpaperOffset((count - 1) * width);
        }
        this.mFirstLayout = DEBUG_TOUCH;
        this.mIgnoreRestore = DEBUG_TOUCH;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int childLeft = 0;
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() != 8) {
                int childWidth = child.getMeasuredWidth();
                child.layout(childLeft, 0, childLeft + childWidth, child.getMeasuredHeight());
                childLeft += childWidth;
            }
        }
        initPageIndicator();
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
        int screen = indexOfChild(child);
        if (screen == this.mCurrentScreen && this.mScroller.isFinished()) {
            return DEBUG_TOUCH;
        }
        if (!this.mLauncher.isWorkspaceLocked()) {
            snapToScreen(screen);
        }
        return SCROLL_DOWN;
    }

    @Override // android.view.ViewGroup
    protected boolean onRequestFocusInDescendants(int direction, Rect previouslyFocusedRect) {
        int focusableScreen;
        if (!this.mLauncher.getMenuManager().isOpened()) {
            Folder openFolder = getOpenFolder();
            if (openFolder != null) {
                return openFolder.requestFocus(direction, previouslyFocusedRect);
            }
            if (this.mNextScreen != -1) {
                focusableScreen = this.mNextScreen;
            } else {
                focusableScreen = this.mCurrentScreen;
            }
            View child = getChildAt(focusableScreen);
            if (child != null) {
                child.requestFocus(direction, previouslyFocusedRect);
            }
        }
        return DEBUG_TOUCH;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchUnhandledMove(View focused, int direction) {
        if (direction == 17) {
            if (getCurrentScreen() > 0) {
                snapToScreen(getCurrentScreen() - 1);
                return SCROLL_DOWN;
            }
        } else if (direction == 66 && getCurrentScreen() < getChildCount() - 1) {
            snapToScreen(getCurrentScreen() + 1);
            return SCROLL_DOWN;
        }
        return super.dispatchUnhandledMove(focused, direction);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void addFocusables(ArrayList<View> views, int direction, int focusableMode) {
        if (!this.mLauncher.getMenuManager().isOpened()) {
            Folder openFolder = getOpenFolder();
            if (openFolder == null) {
                getChildAt(this.mCurrentScreen).addFocusables(views, direction);
                if (direction == 17) {
                    if (this.mCurrentScreen > 0) {
                        getChildAt(this.mCurrentScreen - 1).addFocusables(views, direction);
                        return;
                    }
                    return;
                } else {
                    if (direction == 66 && this.mCurrentScreen < getChildCount() - 1) {
                        getChildAt(this.mCurrentScreen + 1).addFocusables(views, direction);
                        return;
                    }
                    return;
                }
            }
            openFolder.addFocusables(views, direction);
        }
    }

    /* JADX WARN: Code duplicated, block: B:51:0x013c  */
    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int i;
        if (this.mLocked || this.mLauncher.getMenuManager().isOpened()) {
            return SCROLL_DOWN;
        }
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
        this.mVelocityTracker.addMovement(ev);
        int action = ev.getAction();
        if (action == 2) {
            if (this.mTouchState == 1) {
                return SCROLL_DOWN;
            }
            if (this.mTouchState == 2) {
                return DEBUG_TOUCH;
            }
        }
        float x = ev.getX();
        float y = ev.getY();
        switch (action) {
            case 0:
                this.mLastMotionX = x;
                this.mDownX = x;
                this.mLastMotionY = y;
                this.mAllowLongPress = SCROLL_DOWN;
                if (!this.mScroller.isFinished() || this.mLauncher.isAddWidgetState()) {
                    i = 1;
                } else {
                    int pageIndicatorArea = getPageIndicatorArea(getScrollX() + ((int) x), getScrollY() + ((int) y));
                    this.mTouchedPageIndicatorIndex = pageIndicatorArea;
                    if (pageIndicatorArea != -1) {
                        i = 1;
                    } else {
                        i = 0;
                    }
                }
                this.mTouchState = i;
                break;
            case 1:
            case 3:
                if (this.mTouchState != 1) {
                    CellLayout currentScreen = (CellLayout) getChildAt(this.mCurrentScreen);
                    if (!currentScreen.lastDownOnOccupiedCell()) {
                        this.mWallpaperManager.sendWallpaperCommand(getWindowToken(), "android.wallpaper.tap", (int) ev.getX(), (int) ev.getY(), 0, null);
                    }
                }
                clearChildrenCache();
                this.mTouchState = 0;
                this.mAllowLongPress = DEBUG_TOUCH;
                break;
            case 2:
                int xDiff = (int) Math.abs(x - this.mDownX);
                int yDiff = (int) Math.abs(y - this.mLastMotionY);
                int touchSlop = this.mTouchSlop;
                boolean xMoved = xDiff > touchSlop;
                boolean yMoved = yDiff > touchSlop;
                if (xMoved || yMoved) {
                    if (xDiff < yDiff && yMoved) {
                        this.mTouchState = 2;
                    } else if (xMoved) {
                        this.mTouchState = 1;
                        enableChildrenCache(this.mCurrentScreen - 1, this.mCurrentScreen + 1);
                    } else {
                        this.mLastMotionX = x;
                    }
                    if (this.mAllowLongPress) {
                        this.mAllowLongPress = DEBUG_TOUCH;
                        View currentScreen2 = getChildAt(this.mCurrentScreen);
                        currentScreen2.cancelLongPress();
                    }
                } else {
                    this.mLastMotionX = x;
                }
                break;
        }
        return this.mTouchState == 1 ? SCROLL_DOWN : DEBUG_TOUCH;
    }

    void enableChildrenCache(int fromScreen, int toScreen) {
        if (fromScreen > toScreen) {
            fromScreen = toScreen;
            toScreen = fromScreen;
        }
        int count = getChildCount();
        int fromScreen2 = Math.max(fromScreen, 0);
        int toScreen2 = Math.min(toScreen, count - 1);
        for (int i = fromScreen2; i <= toScreen2; i++) {
            CellLayout layout = (CellLayout) getChildAt(i);
            layout.setChildrenDrawnWithCacheEnabled(SCROLL_DOWN);
            layout.setChildrenDrawingCacheEnabled(SCROLL_DOWN);
        }
    }

    void clearChildrenCache() {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            CellLayout layout = (CellLayout) getChildAt(i);
            layout.setChildrenDrawnWithCacheEnabled(DEBUG_TOUCH);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:40:0x009a  */
    /* JADX WARN: Code duplicated, block: B:43:0x00b0  */
    /* JADX WARN: Code duplicated, block: B:45:0x00bb  */
    /* JADX WARN: Code duplicated, block: B:47:0x00bf  */
    /* JADX WARN: Code duplicated, block: B:49:0x00c8  */
    /* JADX WARN: Code duplicated, block: B:50:0x00d5  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        int maxScrollX;
        int minScrollX;
        if (this.mLocked || this.mLauncher.getMenuManager().isOpened()) {
            return SCROLL_DOWN;
        }
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
        this.mVelocityTracker.addMovement(ev);
        int action = ev.getAction();
        float x = ev.getX();
        float y = ev.getY();
        switch (action) {
            case 0:
                if (!this.mIsAutoScrolling && !this.mScroller.isFinished()) {
                    this.mScroller.abortAnimation();
                } else {
                    if (this.mLauncher.isAddWidgetState()) {
                        this.mIsSingleTap = SCROLL_DOWN;
                    }
                    int pageIndicatorArea = getPageIndicatorArea(getScrollX() + ((int) x), getScrollY() + ((int) y));
                    this.mTouchedPageIndicatorIndex = pageIndicatorArea;
                    if (pageIndicatorArea != -1) {
                        this.mIsSingleTap = SCROLL_DOWN;
                    }
                }
                this.mLastMotionX = x;
                this.mDownX = x;
                this.mLastMotionY = y;
                return SCROLL_DOWN;
            case 1:
                if (this.mTouchState == 1) {
                    if (this.mIsSingleTap) {
                        int index = getPageIndicatorArea(getScrollX() + ((int) x), getScrollY() + ((int) y));
                        if (this.mLauncher.isAddWidgetState() && this.mIsAutoScrolling) {
                            if (!this.mExistWidgetSpace) {
                                removeCallbacks(this.mAutoScrollRunnable);
                                this.mIsAutoScrolling = DEBUG_TOUCH;
                                if (!this.mScroller.isFinished()) {
                                    this.mScroller.abortAnimation();
                                }
                                snapToScreen(this.mStartScreen, getWidth());
                                this.mLauncher.cancelAddWidget();
                                this.mEndScreen = -1;
                            }
                        } else if (index != -1 && index == this.mTouchedPageIndicatorIndex) {
                            snapToScreen(index, getWidth());
                        } else if (this.mLauncher.isAddWidgetState() && this.mScroller.isFinished()) {
                            if (this.mExistWidgetSpace) {
                                this.mLauncher.completeAddWidget(this.mCurrentScreen);
                            } else {
                                removeCallbacks(this.mAutoScrollRunnable);
                                this.mIsAutoScrolling = DEBUG_TOUCH;
                                if (!this.mScroller.isFinished()) {
                                    this.mScroller.abortAnimation();
                                }
                                snapToScreen(this.mStartScreen, getWidth());
                                this.mLauncher.cancelAddWidget();
                                this.mEndScreen = -1;
                            }
                        }
                        this.mIsSingleTap = DEBUG_TOUCH;
                    } else {
                        VelocityTracker velocityTracker = this.mVelocityTracker;
                        velocityTracker.computeCurrentVelocity(SCROLL_RESTART_DURATION, this.mMaximumVelocity);
                        int velocityX = (int) velocityTracker.getXVelocity();
                        int childCount = getChildCount();
                        if (velocityX > this.SNAP_VELOCITY && this.mCurrentScreen >= 0) {
                            snapToScreen(this.mCurrentScreen - 1);
                        } else if (velocityX < (-this.SNAP_VELOCITY) && this.mCurrentScreen <= childCount - 1) {
                            snapToScreen(this.mCurrentScreen + 1);
                        } else {
                            snapToDestination();
                        }
                    }
                    this.mVelocityTracker.recycle();
                    this.mVelocityTracker = null;
                }
                this.mTouchState = 0;
                return SCROLL_DOWN;
            case 2:
                if (this.mTouchState == 1) {
                    if (this.mIsAutoScrolling) {
                        this.mIsSingleTap = SCROLL_DOWN;
                    } else {
                        int deltaX = (int) (this.mLastMotionX - x);
                        int deltaY = (int) (this.mLastMotionY - y);
                        maxScrollX = (getChildAt(getChildCount() - 1).getRight() - getWidth()) + (getWidth() / 2);
                        minScrollX = -(getWidth() / 2);
                        if (this.mIsSingleTap) {
                            if (Math.abs(deltaX) > this.mTouchSlop || Math.abs(deltaY) > this.mTouchSlop) {
                                this.mIsSingleTap = DEBUG_TOUCH;
                                if (this.mPageIndicator != null) {
                                    this.mPageIndicator.show();
                                }
                                this.mLastMotionX = x;
                                if (deltaX < 0) {
                                    if (getScrollX() > minScrollX) {
                                        if (getScrollX() > 0) {
                                            scrollBy(deltaX, 0);
                                        } else {
                                            scrollBy(Math.max(minScrollX - getScrollX(), deltaX), 0);
                                        }
                                        updateWallpaperOffset();
                                    }
                                } else if (deltaX > 0 && getScrollX() < maxScrollX) {
                                    scrollBy(Math.min(maxScrollX - getScrollX(), deltaX), 0);
                                    updateWallpaperOffset();
                                }
                            }
                        } else {
                            if (this.mPageIndicator != null) {
                                this.mPageIndicator.show();
                            }
                            this.mLastMotionX = x;
                            if (deltaX < 0) {
                                if (getScrollX() > minScrollX) {
                                    if (getScrollX() > 0) {
                                        scrollBy(deltaX, 0);
                                    } else {
                                        scrollBy(Math.max(minScrollX - getScrollX(), deltaX), 0);
                                    }
                                    updateWallpaperOffset();
                                }
                            } else if (deltaX > 0 && getScrollX() < maxScrollX) {
                                scrollBy(Math.min(maxScrollX - getScrollX(), deltaX), 0);
                                updateWallpaperOffset();
                            }
                        }
                    }
                }
                return SCROLL_DOWN;
            case 3:
                this.mTouchState = 0;
                return SCROLL_DOWN;
            default:
                return SCROLL_DOWN;
        }
    }

    private int getWhichScreen() {
        int screenWidth = getWidth();
        int count = getChildCount();
        int scrollX = getScrollX();
        int availableToScroll = (getChildAt(count - 1).getRight() - scrollX) - getWidth();
        if (scrollX < 0) {
            return 0;
        }
        if (availableToScroll <= 0) {
            int whichScreen = count - 1;
            return whichScreen;
        }
        int whichScreen2 = ((screenWidth / 2) + scrollX) / screenWidth;
        return whichScreen2;
    }

    private void snapToDestination() {
        snapToScreen(getWhichScreen());
    }

    void snapToScreen(int whichScreen) {
        snapToScreen(whichScreen, 0);
    }

    void snapToScreen(int whichScreen, int duration) {
        clearVacantCache();
        enableChildrenCache(this.mCurrentScreen, whichScreen);
        if (this.mPageIndicator != null) {
            this.mPageIndicator.show();
        }
        android.content.SharedPreferences prefs = getContext().getSharedPreferences(OpenWizardSettings.PREF_NAME, android.content.Context.MODE_PRIVATE);
        boolean loop = prefs.getBoolean(OpenWizardSettings.KEY_FLAG_INFINITE_LOOP, true);
        int count = getChildCount();
        if (loop && count > 1) {
            if (whichScreen < 0) {
                whichScreen = count - 1;
            } else if (whichScreen >= count) {
                whichScreen = 0;
            }
        }
        int whichScreen2 = Math.max(0, Math.min(whichScreen, count - 1));
        boolean changingScreens = whichScreen2 != this.mCurrentScreen;
        if (changingScreens) {
            pauseScreen(this.mCurrentScreen);
        }
        View focusedChild = getFocusedChild();
        if (focusedChild != null && changingScreens && focusedChild == getChildAt(this.mCurrentScreen)) {
            focusedChild.clearFocus();
        }
        int newX = whichScreen2 * getWidth();
        int delta = newX - getScrollX();
        this.mNextScreen = whichScreen2;
        if (duration <= 0) {
            duration = Math.abs(delta) * 2;
        }
        this.mScroller.startScroll(getScrollX(), 0, delta, 0, duration);
        invalidate();
    }

    void startDrag(CellLayout.CellInfo cellInfo) {
        View child = cellInfo.cell;
        if (child.isInTouchMode() || (child instanceof Search)) {
            if (child.getTag() instanceof SamsungAppWidgetInfo) {
                this.mLauncher.getSamsungWidgetPackageManager().pauseWidget(this.mLauncher, (SamsungAppWidgetInfo) child.getTag());
            }
            clearVacantCache();
            this.mDragInfo = cellInfo;
            this.mDragInfo.screen = this.mCurrentScreen;
            CellLayout current = (CellLayout) getChildAt(this.mCurrentScreen);
            current.onDragChild(child);
            this.mDragger.startDrag(child, this, child.getTag(), 0);
            invalidate();
        }
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        SavedState state = new SavedState(super.onSaveInstanceState());
        state.currentScreen = this.mCurrentScreen;
        return state;
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable state) {
        super.onRestoreInstanceState(((AbsSavedState) state).getSuperState());
        if (state instanceof SavedState) {
            SavedState savedState = (SavedState) state;
            if (savedState.currentScreen != -1 && !this.mIgnoreRestore) {
                this.mCurrentScreen = savedState.currentScreen;
                Launcher.setScreen(this.mCurrentScreen);
            }
        }
    }

    void addApplicationShortcut(ApplicationInfo info, CellLayout.CellInfo cellInfo, boolean insertAtFirst) {
        CellLayout layout = (CellLayout) getChildAt(cellInfo.screen);
        int[] result = new int[2];
        layout.cellToPoint(cellInfo.cellX, cellInfo.cellY, result);
        onDropExternal(result[0], result[1], info, layout, insertAtFirst);
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        CellLayout cellLayout = getCurrentDropLayout();
        if (source != this) {
            onDropExternal(x - xOffset, y - yOffset, dragInfo, cellLayout);
            return;
        }
        if (this.mDragInfo != null) {
            View cell = this.mDragInfo.cell;
            int index = this.mScroller.isFinished() ? this.mCurrentScreen : this.mNextScreen;
            if (index != this.mDragInfo.screen) {
                CellLayout originalCellLayout = (CellLayout) getChildAt(this.mDragInfo.screen);
                originalCellLayout.removeView(cell);
                if (cell != null && cell.getParent() != null) {
                    Log.d("Worksapce", "onDrop() defense code");
                    Log.d("Worksapce", "onDrop() originalCellLayout=" + originalCellLayout + " screen=" + this.mDragInfo.screen);
                    Log.d("Worksapce", "onDrop() cell.getParent()=" + cell.getParent());
                    if (cell.getTag() != null) {
                        ItemInfo item = (ItemInfo) cell.getTag();
                        Log.d("Workspace", "onDrop() cell screen=" + item.screen);
                    }
                    ((ViewGroup) cell.getParent()).removeView(cell);
                }
                cellLayout.addView(cell);
            }
            this.mTargetCell = estimateDropCell(x - xOffset, y - yOffset, this.mDragInfo.spanX, this.mDragInfo.spanY, cell, cellLayout, this.mTargetCell);
            if (this.mTargetCell != null) {
                cellLayout.onDropChild(cell, this.mTargetCell);
                ItemInfo info = (ItemInfo) cell.getTag();
                CellLayout.LayoutParams lp = (CellLayout.LayoutParams) cell.getLayoutParams();
                LauncherModel.moveItemInDatabase(this.mLauncher, info, -100L, index, lp.cellX, lp.cellY);
                if (info instanceof SamsungAppWidgetInfo) {
                    this.mLauncher.getSamsungWidgetPackageManager().resumeWidget(this.mLauncher, (SamsungAppWidgetInfo) info);
                }
                Folder folder = getOpenFolder();
                if (folder != null) {
                    folder.bringToFront();
                }
            }
        }
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragEnter(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        clearVacantCache();
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragOver(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public void onDragExit(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        clearVacantCache();
    }

    private void onDropExternal(int x, int y, Object dragInfo, CellLayout cellLayout) {
        onDropExternal(x, y, dragInfo, cellLayout, DEBUG_TOUCH);
    }

    private void onDropExternal(int x, int y, Object dragInfo, CellLayout cellLayout, boolean insertAtFirst) {
        View view;
        Folder folder = getOpenFolder();
        boolean isFolder = folder != null;
        if (isFolder && (folder instanceof UserFolder)) {
            UserFolder uf = (UserFolder) folder;
            uf.onDrop(null, x, y, 0, 0, dragInfo);
            return;
        }
        ItemInfo info = (ItemInfo) dragInfo;
        switch (info.itemType) {
            case 0:
            case 1:
                if (info.container == -1) {
                    info = new ApplicationInfo((ApplicationInfo) info);
                }
                view = this.mLauncher.createShortcut(R.layout.application, cellLayout, (ApplicationInfo) info);
                break;
            case 2:
                view = FolderIcon.fromXml(R.layout.folder_icon, this.mLauncher, (ViewGroup) getChildAt(this.mCurrentScreen), (UserFolderInfo) info);
                break;
            default:
                throw new IllegalStateException("Unknown item type: " + info.itemType);
        }
        cellLayout.addView(view, insertAtFirst ? 0 : -1);
        view.setOnLongClickListener(this.mLongClickListener);
        this.mTargetCell = estimateDropCell(x, y, 1, 1, view, cellLayout, this.mTargetCell);
        if (this.mTargetCell != null) {
            cellLayout.onDropChild(view, this.mTargetCell);
            CellLayout.LayoutParams lp = (CellLayout.LayoutParams) view.getLayoutParams();
            LauncherModel model = Launcher.getModel();
            model.addDesktopItem(info);
            LauncherModel.addOrMoveItemInDatabase(this.mLauncher, info, -100L, this.mCurrentScreen, lp.cellX, lp.cellY);
            if (isFolder) {
                folder.bringToFront();
            }
        }
    }

    private CellLayout getCurrentDropLayout() {
        int index = this.mScroller.isFinished() ? this.mCurrentScreen : this.mNextScreen;
        return (CellLayout) getChildAt(index);
    }

    @Override // com.sec.android.app.twlauncher.DropTarget
    public boolean acceptDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        CellLayout layout = getCurrentDropLayout();
        CellLayout.CellInfo cellInfo = this.mDragInfo;
        int spanX = cellInfo == null ? 1 : cellInfo.spanX;
        int spanY = cellInfo == null ? 1 : cellInfo.spanY;
        if (this.mVacantCache == null) {
            View ignoreView = cellInfo == null ? null : cellInfo.cell;
            this.mVacantCache = layout.findAllVacantCells(null, ignoreView);
        }
        return this.mVacantCache.findCellForSpan(this.mTempEstimate, spanX, spanY, DEBUG_TOUCH);
    }

    public Rect estimateDropLocation(int x, int y, int xOffset, int yOffset, Rect recycle) {
        CellLayout layout = getCurrentDropLayout();
        CellLayout.CellInfo cellInfo = this.mDragInfo;
        int spanX = cellInfo == null ? 1 : cellInfo.spanX;
        int spanY = cellInfo == null ? 1 : cellInfo.spanY;
        View ignoreView = cellInfo == null ? null : cellInfo.cell;
        Rect location = recycle != null ? recycle : new Rect();
        int[] dropCell = estimateDropCell(x - xOffset, y - yOffset, spanX, spanY, ignoreView, layout, this.mTempCell);
        if (dropCell == null) {
            return null;
        }
        layout.cellToPoint(dropCell[0], dropCell[1], this.mTempEstimate);
        location.left = this.mTempEstimate[0];
        location.top = this.mTempEstimate[1];
        layout.cellToPoint(dropCell[0] + spanX, dropCell[1] + spanY, this.mTempEstimate);
        location.right = this.mTempEstimate[0];
        location.bottom = this.mTempEstimate[1];
        return location;
    }

    private int[] estimateDropCell(int pixelX, int pixelY, int spanX, int spanY, View ignoreView, CellLayout layout, int[] recycle) {
        if (this.mVacantCache == null) {
            this.mVacantCache = layout.findAllVacantCells(null, ignoreView);
        }
        return layout.findNearestVacantArea(pixelX, pixelY, spanX, spanY, this.mVacantCache, recycle);
    }

    void setLauncher(Launcher launcher) {
        this.mLauncher = launcher;
    }

    public void setDragger(DragController dragger) {
        this.mDragger = dragger;
    }

    @Override // com.sec.android.app.twlauncher.DragSource
    public void onDropCompleted(View target, boolean success) {
        clearVacantCache();
        if (success) {
            if (target != this && this.mDragInfo != null) {
                CellLayout cellLayout = (CellLayout) getChildAt(this.mDragInfo.screen);
                cellLayout.removeView(this.mDragInfo.cell);
                Object tag = this.mDragInfo.cell.getTag();
                Launcher.getModel().removeDesktopItem((ItemInfo) tag);
            }
        } else if (this.mDragInfo != null) {
            CellLayout cellLayout2 = (CellLayout) getChildAt(this.mDragInfo.screen);
            cellLayout2.onDropAborted(this.mDragInfo.cell);
        }
        this.mDragInfo = null;
    }

    @Override // com.sec.android.app.twlauncher.DragScroller
    public void scrollLeft() {
        clearVacantCache();
        if (this.mNextScreen == -1 && this.mCurrentScreen >= 0 && this.mScroller.isFinished()) {
            snapToScreen(this.mCurrentScreen - 1);
        }
    }

    @Override // com.sec.android.app.twlauncher.DragScroller
    public void scrollRight() {
        clearVacantCache();
        if (this.mNextScreen == -1 && this.mCurrentScreen <= getChildCount() - 1 && this.mScroller.isFinished()) {
            snapToScreen(this.mCurrentScreen + 1);
        }
    }

    public int getScreenForView(View v) {
        if (v != null) {
            ViewParent vp = v.getParent();
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                if (vp == getChildAt(i)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private Search findSearchWidget(CellLayout screen) {
        int count = screen.getChildCount();
        for (int i = 0; i < count; i++) {
            View v = screen.getChildAt(i);
            if (v instanceof Search) {
                return (Search) v;
            }
        }
        return null;
    }

    public Search findSearchWidgetOnCurrentScreen() {
        CellLayout currentScreen = (CellLayout) getChildAt(this.mCurrentScreen);
        return findSearchWidget(currentScreen);
    }

    public Folder getFolderForTag(Object tag) {
        int screenCount = getChildCount();
        for (int screen = 0; screen < screenCount; screen++) {
            CellLayout currentScreen = (CellLayout) getChildAt(screen);
            int count = currentScreen.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = currentScreen.getChildAt(i);
                CellLayout.LayoutParams lp = (CellLayout.LayoutParams) child.getLayoutParams();
                if (lp.cellHSpan == 4 && lp.cellVSpan == 4 && (child instanceof Folder)) {
                    Folder f = (Folder) child;
                    if (f.getInfo() == tag) {
                        return f;
                    }
                }
            }
        }
        return null;
    }

    public View getViewForTag(Object tag) {
        int screenCount = getChildCount();
        for (int screen = 0; screen < screenCount; screen++) {
            CellLayout currentScreen = (CellLayout) getChildAt(screen);
            int count = currentScreen.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = currentScreen.getChildAt(i);
                if (child.getTag() == tag) {
                    return child;
                }
            }
        }
        return null;
    }

    public void unlock() {
        this.mLocked = DEBUG_TOUCH;
    }

    public void lock() {
        this.mLocked = SCROLL_DOWN;
    }

    public boolean allowLongPress() {
        return this.mAllowLongPress;
    }

    public void setAllowLongPress(boolean allowLongPress) {
        this.mAllowLongPress = allowLongPress;
    }

    void removeShortcutsForPackage(String packageName) {
        Folder folder;
        ArrayList<View> childrenToRemove = new ArrayList<>();
        LauncherModel model = Launcher.getModel();
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            CellLayout layout = (CellLayout) getChildAt(i);
            int childCount = layout.getChildCount();
            childrenToRemove.clear();
            for (int j = 0; j < childCount; j++) {
                View view = layout.getChildAt(j);
                Object tag = view.getTag();
                if (tag instanceof ApplicationInfo) {
                    ApplicationInfo info = (ApplicationInfo) tag;
                    Intent intent = info.intent;
                    ComponentName name = intent.getComponent();
                    if ("android.intent.action.MAIN".equals(intent.getAction()) && name != null && packageName.equals(name.getPackageName())) {
                        model.removeDesktopItem(info);
                        LauncherModel.deleteItemFromDatabase(this.mLauncher, info);
                        childrenToRemove.add(view);
                    }
                } else if (tag instanceof UserFolderInfo) {
                    ArrayList<ApplicationInfo> contents = ((UserFolderInfo) tag).contents;
                    ArrayList<ApplicationInfo> toRemove = new ArrayList<>(1);
                    int contentsCount = contents.size();
                    boolean removedFromFolder = DEBUG_TOUCH;
                    for (int k = 0; k < contentsCount; k++) {
                        ApplicationInfo appInfo = contents.get(k);
                        Intent intent2 = appInfo.intent;
                        ComponentName name2 = intent2.getComponent();
                        if ("android.intent.action.MAIN".equals(intent2.getAction()) && name2 != null && packageName.equals(name2.getPackageName())) {
                            toRemove.add(appInfo);
                            LauncherModel.deleteItemFromDatabase(this.mLauncher, appInfo);
                            removedFromFolder = SCROLL_DOWN;
                        }
                    }
                    contents.removeAll(toRemove);
                    if (removedFromFolder && (folder = getOpenFolder()) != null) {
                        folder.notifyDataSetChanged();
                    }
                }
            }
            int childCount2 = childrenToRemove.size();
            for (int j2 = 0; j2 < childCount2; j2++) {
                layout.removeViewInLayout(childrenToRemove.get(j2));
            }
            if (childCount2 > 0) {
                layout.requestLayout();
                layout.invalidate();
            }
        }
    }

    void updateShortcutsForPackage(String packageName) {
        Drawable icon;
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            CellLayout layout = (CellLayout) getChildAt(i);
            int childCount = layout.getChildCount();
            for (int j = 0; j < childCount; j++) {
                View view = layout.getChildAt(j);
                Object tag = view.getTag();
                if (tag instanceof ApplicationInfo) {
                    ApplicationInfo info = (ApplicationInfo) tag;
                    Intent intent = info.intent;
                    ComponentName name = intent.getComponent();
                    if (info.itemType == 0 && "android.intent.action.MAIN".equals(intent.getAction()) && name != null && packageName.equals(name.getPackageName()) && (icon = Launcher.getModel().getApplicationInfoIcon(this.mLauncher.getPackageManager(), info)) != null && icon != info.icon) {
                        info.icon.setCallback(null);
                        info.icon = Utilities.createIconThumbnail(icon, getContext());
                        info.filtered = SCROLL_DOWN;
                        ((TextView) view).setCompoundDrawablesWithIntrinsicBounds((Drawable) null, info.icon, (Drawable) null, (Drawable) null);
                    }
                }
            }
        }
    }

    void moveToDefaultScreen() {
        snapToScreen(0, getWidth());
        getChildAt(this.mDefaultScreen).requestFocus();
    }

    void pauseScreen(int which) {
        CellLayout cell = (CellLayout) getChildAt(which);
        if (cell != null) {
            int itemCount = cell.getChildCount();
            for (int i = 0; i < itemCount; i++) {
                View view = cell.getChildAt(i);
                Object tag = view.getTag();
                if (tag instanceof SamsungAppWidgetInfo) {
                    this.mLauncher.getSamsungWidgetPackageManager().pauseWidget(this.mLauncher, (SamsungAppWidgetInfo) tag);
                }
            }
        }
    }

    void resumeScreen(int which) {
        CellLayout cell = (CellLayout) getChildAt(which);
        if (cell != null) {
            int itemCount = cell.getChildCount();
            for (int i = 0; i < itemCount; i++) {
                View view = cell.getChildAt(i);
                Object tag = view.getTag();
                if (tag instanceof SamsungAppWidgetInfo) {
                    this.mLauncher.getSamsungWidgetPackageManager().resumeWidget(this.mLauncher, (SamsungAppWidgetInfo) tag);
                }
            }
        }
    }

    void resume(int which) {
        int width = getWidth();
        if (width != 0 && which >= 0) {
            Scroller scroller = this.mScroller;
            if (scroller != null && !scroller.isFinished()) {
                scroller.abortAnimation();
            }
            scrollTo(which * width, 0);
        }
    }

    void ignoreRestore(boolean ignore) {
        this.mIgnoreRestore = ignore;
    }

    int getPageIndicatorArea(int x, int y) {
        if (this.mPageIndicator == null) {
            return -1;
        }
        return this.mPageIndicator.getPageTouchArea(x, y);
    }

    public static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.sec.android.app.twlauncher.Workspace.SavedState.1
            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel in) {
                return new SavedState(in);
            }

            @Override // android.os.Parcelable.Creator
            public SavedState[] newArray(int size) {
                return new SavedState[size];
            }
        };
        int currentScreen;

        SavedState(Parcelable superState) {
            super(superState);
            this.currentScreen = -1;
        }

        SavedState(Parcel in) {
            super(in);
            this.currentScreen = -1;
            this.currentScreen = in.readInt();
        }

        @Override // android.view.View.BaseSavedState, android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel out, int flags) {
            super.writeToParcel(out, flags);
            out.writeInt(this.currentScreen);
        }
    }

    void setAtuoScrollScreen(int screen) {
        this.mStartScreen = this.mCurrentScreen;
        this.mEndScreen = screen;
        this.mScrollDirection = this.mEndScreen - this.mStartScreen;
        this.mIsAutoScrolling = SCROLL_DOWN;
        postDelayed(this.mAutoScrollRunnable, 1000L);
    }

    void stopAutoScrollRunnable() {
        removeCallbacks(this.mAutoScrollRunnable);
        this.mIsAutoScrolling = DEBUG_TOUCH;
    }
}
