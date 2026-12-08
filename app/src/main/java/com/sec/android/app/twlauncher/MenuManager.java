package com.sec.android.app.twlauncher;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.DataSetObserver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Scroller;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class MenuManager extends ViewGroup implements DragController.DragListener, DragScroller, DragSource {
    public static final int ANIMATION_TIME = 500;
    private static final boolean DEBUG = false;
    private static final boolean DEBUG_TOUCH = false;
    public static final int EDIT_MODE = 2;
    private static final int INVALID_SCREEN = -1;
    public static final int ITEM_ANIMATION_TIME = 300;
    public static final int ITEM_NUM_OF_PAGE = 16;
    public static final int LAUNCH_MODE_DEFAULT = 0;
    public static final int LAUNCH_MODE_LIST = 1;
    private static final String LOG_TAG = "MenuManager";
    private static final boolean MENU_PAGE_LOOPING = false;
    private static final boolean SCROLL_DOWN = true;
    private static final boolean TEST_AUTOSCROLL = false;
    private static final int TOUCH_STATE_REST = 0;
    private static final int TOUCH_STATE_SCROLLING = 1;
    private int SNAP_VELOCITY;
    private ApplicationsAdapter mAdapter;
    private Animation mAniFadeIn;
    private Animation mAniFadeOut;
    private int mCurrentScreen;
    private AdapterDataSetObserver mDataSetObserver;
    private Bitmap mDeleteIcon;
    private float mDownX;
    int mDragCell;
    private Rect mDragRect;
    View mDragView;
    private DragController mDragger;
    int mDropCell;
    private Bitmap mEditMenuBg;
    private Bitmap mEditTopBg;
    private boolean mEnablePageIndicatorShowHide;
    private boolean mFirstLayout;
    private boolean mIsScroll;
    private boolean mIsSingleTap;
    private float mLastMotionX;
    private float mLastMotionY;
    private Launcher mLauncher;
    private boolean mLocked;
    private int mMaximumVelocity;
    private int mMode;
    private int mNextScreen;
    private View.OnClickListener mOnClickListener;
    private View.OnLongClickListener mOnLongClickListener;
    private int mOrientation;
    private PageIndicator mPageIndicator;
    private int mPageIndicatorGap;
    private Drawable mPageIndicatorLarge;
    private int mPageIndicatorLeft;
    private Drawable mPageIndicatorMiddle;
    private Drawable mPageIndicatorMore;
    private int mPageIndicatorMoreGap;
    private Drawable mPageIndicatorSmall;
    private int mPageIndicatorTop;
    private Paint mPaint;
    private int[] mPoint;
    private Scroller mScroller;
    private int mTempPage;
    private int mTextSize;
    private int mTopOffset;
    private int mTouchSlop;
    private int mTouchState;
    private int mTouchedPageIndicatorIndex;
    private UpdateDBTask mUpdateDBTask;
    private VelocityTracker mVelocityTracker;
    private WallpaperManager mWallpaperManager;

    public MenuManager(Context context) {
        this(context, null);
    }

    public MenuManager(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MenuManager(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.SNAP_VELOCITY = 200;
        this.mFirstLayout = SCROLL_DOWN;
        this.mNextScreen = -1;
        this.mTouchState = 0;
        this.mMode = 0;
        this.mPoint = new int[2];
        this.mDragRect = new Rect();
        this.mOrientation = 1;
        this.mOnClickListener = new View.OnClickListener() { // from class: com.sec.android.app.twlauncher.MenuManager.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Object tag = view.getTag();
                if (tag != null && (tag instanceof ApplicationInfo)) {
                    ApplicationInfo app = (ApplicationInfo) tag;
                    if (MenuManager.this.mMode != 2) {
                        MenuManager.this.mLauncher.startActivitySafely(app.intent);
                    } else if (!app.systemApp) {
                        MenuManager.this.mLauncher.showDeleteApplication(app.intent.getComponent().getPackageName());
                    }
                }
            }
        };
        this.mOnLongClickListener = new View.OnLongClickListener() { // from class: com.sec.android.app.twlauncher.MenuManager.5
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                if (!view.isInTouchMode()) {
                    return false;
                }
                Object tag = view.getTag();
                if (tag != null && (tag instanceof ApplicationInfo)) {
                    ApplicationInfo app = (ApplicationInfo) tag;
                    if (MenuManager.this.mMode != 2) {
                        MenuManager.this.mDragger.startDrag(view, MenuManager.this, app, 1);
                        MenuManager.this.mLauncher.closeAllApplications();
                    } else {
                        AppMenu menu = (AppMenu) MenuManager.this.getChildAt(MenuManager.this.getDropScreen());
                        for (int i = 0; i < menu.getChildCount(); i++) {
                            if (menu.getChildAt(i) == view) {
                                MenuManager.this.mDragView = view;
                                MenuManager.this.mDragCell = i;
                                break;
                            }
                        }
                        MenuManager.this.mDragger.startDrag(view, MenuManager.this, app, 0);
                    }
                }
                return MenuManager.SCROLL_DOWN;
            }
        };
        init();
    }

    private void init() {
        Resources res = getResources();
        this.mOrientation = res.getConfiguration().orientation;
        this.mScroller = new Scroller(getContext());
        this.mCurrentScreen = 0;
        this.mPaint = new Paint();
        this.mPaint.setDither(false);
        ViewConfiguration configuration = ViewConfiguration.get(getContext());
        this.mTouchSlop = configuration.getScaledTouchSlop();
        this.mMaximumVelocity = configuration.getScaledMaximumFlingVelocity();
        this.SNAP_VELOCITY = configuration.getScaledMinimumFlingVelocity() * 6;
        if (this.mDeleteIcon == null) {
            this.mDeleteIcon = BitmapFactory.decodeResource(res, R.drawable.homescreen_menu_icon_delete);
        }
        if (this.mEditTopBg == null) {
            this.mEditTopBg = BitmapFactory.decodeResource(res, R.drawable.homescreen_menu_icon_edit_bg);
        }
        if (this.mEditMenuBg == null) {
            this.mEditMenuBg = this.mEditTopBg;
        }
        this.mPageIndicatorSmall = res.getDrawable(R.drawable.homescreen_menu_page_focus_small);
        this.mPageIndicatorMiddle = res.getDrawable(R.drawable.homescreen_menu_page_focus_middle);
        this.mPageIndicatorLarge = res.getDrawable(R.drawable.homescreen_menu_page_focus_large);
        this.mPageIndicatorMore = res.getDrawable(R.drawable.homescreen_menu_page_more);
        this.mTopOffset = res.getDimensionPixelSize(R.dimen.menu_top_offset);
        this.mTextSize = res.getDimensionPixelSize(R.dimen.pageindicator_fontsize);
        this.mPageIndicatorGap = res.getDimensionPixelSize(R.dimen.pageindicator_gap);
        this.mPageIndicatorMoreGap = res.getDimensionPixelSize(R.dimen.pageindicator_moregap);
        this.mPageIndicatorSmall.setBounds(0, 0, this.mPageIndicatorSmall.getIntrinsicWidth(), this.mPageIndicatorSmall.getIntrinsicHeight());
        this.mPageIndicatorMiddle.setBounds(0, 0, this.mPageIndicatorMiddle.getIntrinsicWidth(), this.mPageIndicatorMiddle.getIntrinsicHeight());
        this.mPageIndicatorLarge.setBounds(0, 0, this.mPageIndicatorLarge.getIntrinsicWidth(), this.mPageIndicatorLarge.getIntrinsicHeight());
        this.mPageIndicatorMore.setBounds(0, 0, this.mPageIndicatorMore.getIntrinsicWidth(), this.mPageIndicatorMore.getIntrinsicHeight());
        this.mEnablePageIndicatorShowHide = res.getBoolean(R.bool.pageindicator_showhide_enable);
        this.mAniFadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_fast);
        this.mAniFadeOut = AnimationUtils.loadAnimation(getContext(), R.anim.fade_out_fast);
        this.mAniFadeIn.setDuration(500L);
        this.mAniFadeOut.setDuration(500L);
        this.mWallpaperManager = WallpaperManager.getInstance(getContext());
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = View.MeasureSpec.getSize(widthMeasureSpec);
        int widthMode = View.MeasureSpec.getMode(widthMeasureSpec);
        if (widthMode != 1073741824) {
            throw new IllegalStateException("Menulayout can only be used in EXACTLY mode.");
        }
        int heightMode = View.MeasureSpec.getMode(heightMeasureSpec);
        if (heightMode != 1073741824) {
            throw new IllegalStateException("Menulayout can only be used in EXACTLY mode.");
        }
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).measure(widthMeasureSpec, heightMeasureSpec);
        }
        if (this.mFirstLayout) {
            scrollTo(this.mCurrentScreen * width, 0);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int childLeft = 0;
        int count = getChildCount();
        int topPadding = this.mTopOffset;
        if (this.mMode == 1) {
            topPadding = 0;
        }
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() != 8) {
                int childWidth = child.getMeasuredWidth();
                child.layout(childLeft, topPadding, childLeft + childWidth, child.getMeasuredHeight());
                childLeft += childWidth;
            }
        }
        initPageIndicator();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        int childCount = getChildCount();
        if (childCount > 0) {
            this.mLauncher.getMenuDrawer().setEnabledProgress(false);
            int measuredWidth = (childCount - 1) * getMeasuredWidth();
            if (childCount > 1) {
                if (this.mCurrentScreen < 0) {
                    this.mCurrentScreen = childCount - 1;
                } else if (this.mCurrentScreen >= childCount) {
                    this.mCurrentScreen = 0;
                }
            }
            boolean fastDraw = this.mTouchState != 1 && this.mNextScreen == -1;
            if (fastDraw) {
                if (this.mCurrentScreen < childCount) {
                    drawChild(canvas, getChildAt(this.mCurrentScreen), getDrawingTime());
                }
            } else {
                long drawingTime = getDrawingTime();
                int diff = this.mCurrentScreen - this.mNextScreen;
                if (this.mNextScreen >= 0 && this.mNextScreen < childCount && Math.abs(diff) == 1) {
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
            if (this.mMode != 1) {
                drawPageIndicator(canvas);
            }
        }
    }

    private void initPageIndicator() {
        int indicatorWidth = this.mPageIndicatorLarge.getIntrinsicWidth();
        int indicatorHeight = this.mPageIndicatorLarge.getIntrinsicHeight();
        int pageCount = getChildCount();
        if (pageCount > 0) {
            if (this.mPageIndicator == null) {
                this.mPageIndicator = new PageIndicator();
            }
            if (pageCount > 9) {
                pageCount = 9;
            }
            PageIndicator indicator = this.mPageIndicator;
            indicator.setPageDrawable(this.mPageIndicatorLarge);
            indicator.setMoreDrawable(this.mPageIndicatorMore);
            indicator.setPageCount(pageCount);
            indicator.setGap(this.mPageIndicatorGap, this.mPageIndicatorMoreGap);
            indicator.setTextSize(this.mTextSize);
            if (this.mEnablePageIndicatorShowHide) {
                indicator.enableShowHide(SCROLL_DOWN);
            } else {
                indicator.enableShowHide(false);
            }
            int indicatorTotalWidth = (indicatorWidth * pageCount) + (this.mPageIndicatorGap * (pageCount > 0 ? pageCount - 1 : 0));
            this.mPageIndicatorLeft = (getWidth() - indicatorTotalWidth) / 2;
            if (this.mTopOffset == 0) {
                this.mPageIndicatorTop = getResources().getDimensionPixelSize(R.dimen.workspace_pageindicator_top);
            } else {
                this.mPageIndicatorTop = (this.mTopOffset - indicatorHeight) / 2;
            }
        }
    }

    private void drawPageIndicator(Canvas canvas) {
        PageIndicator indicator = this.mPageIndicator;
        int pageCount = getChildCount();
        if (pageCount > 0 && indicator != null) {
            int updatedScreen = getWhichScreen();
            if (pageCount > 1) {
                if (updatedScreen < 0) {
                    updatedScreen = pageCount - 1;
                } else if (updatedScreen >= pageCount) {
                    updatedScreen = 0;
                }
            }
            int firstIndex = 0;
            boolean isCenterSort = false;
            boolean drawMore = false;
            if (pageCount > 9) {
                firstIndex = updatedScreen - 4;
                if (firstIndex < 0) {
                    firstIndex = 0;
                } else if (updatedScreen + 4 >= pageCount) {
                    firstIndex = pageCount - 9;
                } else {
                    isCenterSort = SCROLL_DOWN;
                }
                drawMore = SCROLL_DOWN;
            }
            indicator.setFirstTextNum(firstIndex);
            indicator.setOffset(this.mPageIndicatorLeft + getScrollX(), this.mPageIndicatorTop);
            if (isCenterSort) {
                indicator.setCurrentPage(4);
            } else {
                indicator.setCurrentPage(updatedScreen - firstIndex);
            }
            indicator.enableLeftMore(false);
            indicator.enableRightMore(false);
            if (drawMore) {
                if (updatedScreen > 0 && firstIndex > 0) {
                    indicator.enableLeftMore(SCROLL_DOWN);
                }
                if (updatedScreen < pageCount - 1 && firstIndex + 9 < pageCount) {
                    indicator.enableRightMore(SCROLL_DOWN);
                }
            }
            boolean redraw = indicator.draw(canvas);
            if (redraw) {
                postInvalidate();
            }
        }
    }

    int getPageIndicatorArea(int x, int y) {
        if (this.mPageIndicator == null) {
            return -1;
        }
        return this.mPageIndicator.getPageTouchArea(x, y);
    }

    /* JADX WARN: Code duplicated, block: B:40:0x0092  */
    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int i;
        if (this.mLocked) {
            return SCROLL_DOWN;
        }
        if (this.mMode == 1) {
            return false;
        }
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
        this.mVelocityTracker.addMovement(ev);
        int action = ev.getAction();
        if (action == 2 && this.mTouchState != 0) {
            return SCROLL_DOWN;
        }
        float x = ev.getX();
        float y = ev.getY();
        switch (action) {
            case 0:
                this.mLastMotionX = x;
                this.mDownX = x;
                this.mLastMotionY = y;
                enableChildrenCache(this.mCurrentScreen - 1, this.mCurrentScreen + 1);
                if (this.mScroller.isFinished()) {
                    int pageIndicatorArea = getPageIndicatorArea(getScrollX() + ((int) x), getScrollY() + ((int) y));
                    this.mTouchedPageIndicatorIndex = pageIndicatorArea;
                    if (pageIndicatorArea != -1) {
                        i = 1;
                    } else {
                        i = 0;
                    }
                } else {
                    i = 1;
                }
                this.mTouchState = i;
                break;
            case 1:
            case 3:
                clearChildrenCache();
                this.mTouchState = 0;
                break;
            case 2:
                int xDiff = (int) Math.abs(x - this.mDownX);
                int yDiff = (int) Math.abs(y - this.mLastMotionY);
                int touchSlop = this.mTouchSlop;
                boolean xMoved = xDiff > touchSlop;
                boolean yMoved = yDiff > touchSlop;
                if ((xMoved || yMoved) && xMoved) {
                    this.mTouchState = 1;
                } else {
                    this.mLastMotionX = x;
                }
                break;
        }
        boolean ret = this.mTouchState != 0;
        return ret;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:29:0x00d6  */
    /* JADX WARN: Code duplicated, block: B:32:0x00f2  */
    /* JADX WARN: Code duplicated, block: B:34:0x0100  */
    /* JADX WARN: Code duplicated, block: B:36:0x0107  */
    /* JADX WARN: Code duplicated, block: B:37:0x0111  */
    /* JADX WARN: Code duplicated, block: B:38:0x0128  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        int count;
        int maxScrollX;
        int minScrollX;
        if (this.mLocked) {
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
                if (!this.mScroller.isFinished()) {
                    this.mScroller.abortAnimation();
                }
                this.mLastMotionX = x;
                this.mDownX = x;
                this.mLastMotionY = y;
                int pageIndicatorArea = getPageIndicatorArea(getScrollX() + ((int) x), getScrollY() + ((int) y));
                this.mTouchedPageIndicatorIndex = pageIndicatorArea;
                if (pageIndicatorArea != -1) {
                    this.mIsSingleTap = SCROLL_DOWN;
                }
                return SCROLL_DOWN;
            case 1:
                if (this.mTouchState == 1) {
                    if (this.mIsSingleTap) {
                        int index = getPageIndicatorArea(getScrollX() + ((int) x), getScrollY() + ((int) y));
                        if (index != -1 && index == this.mTouchedPageIndicatorIndex) {
                            if (index == -2) {
                                index = this.mCurrentScreen - 9;
                                if (index < 0) {
                                    index = 0;
                                }
                            } else if (index == -3 && (index = this.mCurrentScreen + 9) >= (count = getChildCount())) {
                                index = count - 1;
                            }
                            snapToScreen(index, getWidth());
                        }
                        this.mIsSingleTap = false;
                    } else {
                        VelocityTracker velocityTracker = this.mVelocityTracker;
                        velocityTracker.computeCurrentVelocity(1000, this.mMaximumVelocity);
                        int velocityX = (int) velocityTracker.getXVelocity();
                        int childCount = getChildCount();
                        if (velocityX > this.SNAP_VELOCITY && this.mCurrentScreen >= 0) {
                            snapToScreen(this.mCurrentScreen - 1);
                        } else if (velocityX < (-this.SNAP_VELOCITY) && this.mCurrentScreen <= childCount - 1) {
                            snapToScreen(this.mCurrentScreen + 1);
                        } else {
                            snapToDestination();
                        }
                        this.mVelocityTracker.recycle();
                        this.mVelocityTracker = null;
                        this.mTouchState = 0;
                    }
                } else {
                    this.mTouchState = 0;
                }
                return SCROLL_DOWN;
            case 2:
                if (this.mTouchState == 1) {
                    int deltaX = (int) (this.mLastMotionX - x);
                    maxScrollX = (getChildAt(getChildCount() - 1).getRight() - getWidth()) + (getWidth() / 2);
                    minScrollX = -(getWidth() / 2);
                    if (this.mIsSingleTap) {
                        int deltaY = (int) (this.mLastMotionY - y);
                        if (Math.abs(deltaX) > this.mTouchSlop || Math.abs(deltaY) > this.mTouchSlop) {
                            this.mIsSingleTap = false;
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
                                }
                            } else if (deltaX > 0 && getScrollX() < maxScrollX) {
                                scrollBy(Math.min(maxScrollX - getScrollX(), deltaX), 0);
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
                            }
                        } else if (deltaX > 0 && getScrollX() < maxScrollX) {
                            scrollBy(Math.min(maxScrollX - getScrollX(), deltaX), 0);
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

    @Override // android.view.View
    public void computeScroll() {
        if (this.mMode == 1) {
            if (!this.mScroller.isFinished()) {
                this.mScroller.abortAnimation();
            }
            this.mNextScreen = -1;
            return;
        }
        if (this.mScroller.computeScrollOffset()) {
            scrollTo(this.mScroller.getCurrX(), this.mScroller.getCurrY());
            getChildCount();
            postInvalidate();
            return;
        }
        if (this.mNextScreen != -1) {
            int count = getChildCount();
            this.mCurrentScreen = Math.max(0, Math.min(this.mNextScreen, count - 1));
            if (this.mTouchState != 1 && this.mPageIndicator != null) {
                this.mPageIndicator.hide();
            }
            this.mNextScreen = -1;
            clearChildrenCache();
            postInvalidate();
        }
    }

    public int getWhichScreen() {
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
        enableChildrenCache(this.mCurrentScreen - 1, this.mCurrentScreen + 1);
        if (this.mPageIndicator != null) {
            this.mPageIndicator.show();
        }
        int childCount = getChildCount();
        int whichScreen2 = Math.max(0, Math.min(whichScreen, childCount - 1));
        boolean changingScreens = whichScreen2 != this.mCurrentScreen;
        View focusedChild = getFocusedChild();
        if (focusedChild != null && changingScreens && focusedChild == getChildAt(this.mCurrentScreen)) {
            focusedChild.clearFocus();
        }
        int newX = whichScreen2 * getWidth();
        int delta = newX - getScrollX();
        if (whichScreen2 < 0) {
            whichScreen2 = childCount - 1;
        } else if (whichScreen2 >= childCount) {
            whichScreen2 = 0;
        }
        this.mNextScreen = whichScreen2;
        if (duration <= 0) {
            duration = Math.abs(delta) * 2;
        }
        this.mScroller.startScroll(getScrollX(), 0, delta, 0, duration);
        invalidate();
    }

    void enableChildrenCache(int fromScreen, int toScreen) {
        if (fromScreen > toScreen) {
            fromScreen = toScreen;
            toScreen = fromScreen;
        }
        int count = getChildCount();
        int cached = -1;
        if (count > 1) {
            if (fromScreen < 0) {
                cached = count - 1;
                AppMenu layout = (AppMenu) getChildAt(cached);
                layout.setChildrenDrawnWithCacheEnabled(SCROLL_DOWN);
                layout.setChildrenDrawingCacheEnabled(SCROLL_DOWN);
            } else if (toScreen >= count) {
                cached = 0;
                AppMenu layout2 = (AppMenu) getChildAt(0);
                layout2.setChildrenDrawnWithCacheEnabled(SCROLL_DOWN);
                layout2.setChildrenDrawingCacheEnabled(SCROLL_DOWN);
            }
        }
        int fromScreen2 = Math.max(fromScreen, 0);
        int toScreen2 = Math.min(toScreen, count - 1);
        for (int i = fromScreen2; i <= toScreen2; i++) {
            if (cached != i) {
                AppMenu layout3 = (AppMenu) getChildAt(i);
                layout3.setChildrenDrawnWithCacheEnabled(SCROLL_DOWN);
                layout3.setChildrenDrawingCacheEnabled(SCROLL_DOWN);
            }
        }
    }

    void clearChildrenCache() {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            AppMenu layout = (AppMenu) getChildAt(i);
            layout.setChildrenDrawnWithCacheEnabled(false);
        }
    }

    public void animateOpen() {
        if (this.mLauncher != null) {
            this.mLauncher.stopSearch();
            this.mLauncher.setWallpaperVisiblity(false);
            if (this.mLauncher.getWorkspace() != null) {
                this.mLauncher.getWorkspace().setVisibility(4);
            }
        }
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).setVisibility(4);
        }
        this.mLauncher.getMenuDrawer().startAnimation(this.mAniFadeIn);
        this.mLauncher.getMenuDrawer().setVisibility(0);
        this.mLauncher.getMenuDrawer().setEnabledProgress(SCROLL_DOWN);
        this.mLauncher.getAppShortcutZone().changeApplicationsIcon();
        this.mLauncher.getAppShortcutZone().drawBg(SCROLL_DOWN, SCROLL_DOWN);
        post(new Runnable() { // from class: com.sec.android.app.twlauncher.MenuManager.1
            @Override // java.lang.Runnable
            public void run() {
                int count2 = MenuManager.this.getChildCount();
                for (int i2 = 0; i2 < count2; i2++) {
                    MenuManager.this.getChildAt(i2).setVisibility(0);
                }
            }
        });
    }

    public void animateClose() {
        if (this.mLauncher != null) {
            this.mLauncher.setWallpaperVisiblity(SCROLL_DOWN);
            if (this.mLauncher.getWorkspace() != null) {
                this.mLauncher.getWorkspace().setVisibility(0);
            }
        }
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).setVisibility(4);
        }
        this.mLauncher.getMenuDrawer().startAnimation(this.mAniFadeOut);
        this.mLauncher.getMenuDrawer().setVisibility(8);
        this.mLauncher.getMenuDrawer().setEnabledProgress(false);
        this.mLauncher.getAppShortcutZone().changeApplicationsIcon();
        this.mLauncher.getAppShortcutZone().drawBg(false, SCROLL_DOWN);
    }

    public void open() {
        if (this.mLauncher != null) {
            this.mLauncher.stopSearch();
            this.mLauncher.setWallpaperVisiblity(false);
            if (this.mLauncher.getWorkspace() != null) {
                this.mLauncher.getWorkspace().setVisibility(4);
            }
        }
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).setVisibility(0);
        }
        this.mLauncher.getMenuDrawer().setVisibility(0);
        this.mLauncher.getMenuDrawer().setEnabledProgress(SCROLL_DOWN);
        this.mLauncher.getAppShortcutZone().changeApplicationsIcon();
        this.mLauncher.getAppShortcutZone().drawBg(SCROLL_DOWN, false);
    }

    public void close() {
        if (this.mLauncher != null) {
            this.mLauncher.setWallpaperVisiblity(SCROLL_DOWN);
            if (this.mLauncher.getWorkspace() != null) {
                this.mLauncher.getWorkspace().setVisibility(0);
            }
        }
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).setVisibility(4);
        }
        this.mLauncher.getMenuDrawer().setVisibility(8);
        this.mLauncher.getMenuDrawer().setEnabledProgress(false);
        this.mLauncher.getAppShortcutZone().changeApplicationsIcon();
        this.mLauncher.getAppShortcutZone().drawBg(false, false);
    }

    public boolean isOpened() {
        if (this.mLauncher.getMenuDrawer().getVisibility() == 0) {
            return SCROLL_DOWN;
        }
        return false;
    }

    public void setMode(int mode) {
        if (this.mMode != mode) {
            this.mMode = mode;
            if (!this.mScroller.isFinished()) {
                this.mScroller.abortAnimation();
                computeScroll();
            }
            if (mode == 2) {
                ((DragLayer) this.mDragger).setDragMenuListener(this);
                updateMenu();
                return;
            }
            ((DragLayer) this.mDragger).setDragMenuListener(null);
            if (this.mAdapter != null) {
                this.mAdapter.setNotifyOnChange(SCROLL_DOWN);
                this.mAdapter.sort(new LauncherModel.TopApplicationInfoComparator());
            }
            this.mLauncher.saveMenuMode(mode);
        }
    }

    public int getMode() {
        return this.mMode;
    }

    public void unlock() {
        this.mLocked = false;
    }

    public void lock() {
        this.mLocked = SCROLL_DOWN;
    }

    public boolean acceptDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        return SCROLL_DOWN;
    }

    public void onDragEnter(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    public void onDragExit(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
    }

    public void onDragOver(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        if (x < 50 || x > getWidth() - 50) {
            this.mDragCell = -1;
            return;
        }
        Rect r = this.mDragRect;
        int[] point = this.mPoint;
        View target = this.mLauncher.getAppShortcutZone();
        target.getHitRect(r);
        if (r.contains(x, y)) {
            AppShortcutZone handle = (AppShortcutZone) target;
            int index = handle.getIndexOfCell(x, y);
            if (index != -1 && index != this.mDragCell && this.mDragView != null) {
                View v = this.mDragView;
                if (((View) v.getParent()) instanceof AppShortcutZone) {
                    handle.changeItem(v, index);
                } else {
                    removeItem(v);
                    ApplicationInfo info = (ApplicationInfo) v.getTag();
                    View addView = handle.makeItemView(info);
                    View shiftView = handle.addItem(addView, index);
                    addView.setVisibility(4);
                    if (shiftView.getTag() != null) {
                        View animationView = addItem(shiftView, 0);
                        animationView.setVisibility(4);
                        addView.setVisibility(4);
                        AppMenu menu = (AppMenu) getChildAt(getDropScreen());
                        menu.cellToPoint(0, point);
                        this.mDragger.startAnimation(animationView, shiftView.getLeft() + handle.getLeft(), point[0], shiftView.getTop() + handle.getTop(), menu.getTop() + point[1], getScrollX(), getScrollY(), ITEM_ANIMATION_TIME);
                    }
                    this.mDragView = addView;
                }
                handle.setEditIndex(index);
            } else if (index == -1) {
                View v2 = this.mDragView;
                View parent = (View) v2.getParent();
                AppMenu menu2 = (AppMenu) getChildAt(getDropScreen());
                if (!(parent instanceof AppShortcutZone) && parent != menu2) {
                    removeItem(v2);
                    View dragView = addItem(v2, index);
                    dragView.setVisibility(4);
                    int dropIndex = menu2.indexOfChild(dragView);
                    menu2.setEditIndex(dropIndex);
                    this.mDropCell = dropIndex;
                    this.mDragView = dragView;
                }
            }
            this.mDragCell = index;
            return;
        }
        int index2 = getIndexOfCell(x, y);
        if (index2 != -1 && index2 != this.mDragCell && this.mDragView != null) {
            View v3 = this.mDragView;
            if (((View) v3.getParent()) instanceof AppShortcutZone) {
                ((AppShortcutZone) v3.getParent()).removeItem(v3);
            } else {
                removeItem(v3);
            }
            View dragView2 = addItem(v3, index2);
            dragView2.setVisibility(4);
            AppMenu menu3 = (AppMenu) getChildAt(getDropScreen());
            int dropIndex2 = menu3.indexOfChild(dragView2);
            menu3.setEditIndex(dropIndex2);
            this.mDropCell = dropIndex2;
            this.mDragView = dragView2;
        }
        this.mDragCell = index2;
    }

    public void onDrop(DragSource source, int x, int y, int xOffset, int yOffset, Object dragInfo) {
        int index;
        if (this.mDragView != null) {
            Rect r = this.mDragRect;
            AppShortcutZone shortcut = this.mLauncher.getAppShortcutZone();
            shortcut.getHitRect(r);
            AppMenu menu = (AppMenu) getChildAt(getDropScreen());
            ViewGroup parent = (ViewGroup) this.mDragView.getParent();
            if (parent != null) {
                int[] point = new int[2];
                if (parent instanceof AppShortcutZone) {
                    this.mDragger.startAnimation(this.mDragView, x - xOffset, shortcut.getLeft() + this.mDragView.getLeft(), y - yOffset, shortcut.getTop() + this.mDragView.getTop(), 0.0f, 0.0f, ITEM_ANIMATION_TIME);
                    return;
                }
                if (parent != menu && (((index = getIndexOfCell(x, y)) != -1 && this.mDragView != null) || r.contains(x, y))) {
                    View v = this.mDragView;
                    if (parent instanceof AppShortcutZone) {
                        AppShortcutZone handle = (AppShortcutZone) v.getParent();
                        handle.removeItem(v);
                    } else {
                        removeItem(v);
                    }
                    View dropView = addItem(v, index);
                    dropView.setVisibility(4);
                    int dropCell = menu.indexOfChild(dropView);
                    menu.setEditIndex(dropCell);
                    this.mDragView = dropView;
                }
                menu.cellToPoint(this.mDragView, point);
                this.mDragger.startAnimation(this.mDragView, x - xOffset, (menu.getLeft() + point[0]) - getScrollX(), (y - yOffset) + getScrollY(), menu.getTop() + point[1], getScrollX(), getScrollY(), ITEM_ANIMATION_TIME);
            }
        }
    }

    public void setDragger(DragController dragger) {
        this.mDragger = dragger;
    }

    @Override // com.sec.android.app.twlauncher.DragSource
    public void onDropCompleted(View target, boolean success) {
        if (success) {
            addBlankPage();
        } else if (this.mDragView != null) {
            this.mDragView.setVisibility(0);
        }
        this.mDragView = null;
        this.mDragCell = -1;
        this.mDropCell = -1;
    }

    @Override // com.sec.android.app.twlauncher.DragController.DragListener
    public void onDragEnd() {
    }

    @Override // com.sec.android.app.twlauncher.DragController.DragListener
    public void onDragStart(View v, DragSource source, Object info, int dragAction) {
        if (source instanceof AppShortcutZone) {
            AppShortcutZone shortcut = (AppShortcutZone) source;
            this.mDragView = v;
            int iIndexOfChild = shortcut.indexOfChild(v);
            this.mDropCell = iIndexOfChild;
            this.mDragCell = iIndexOfChild;
            shortcut.setEditIndex(this.mDropCell);
            return;
        }
        AppMenu menu = (AppMenu) getChildAt(getDropScreen());
        if (menu != null) {
            this.mDragView = v;
            int iIndexOfChild2 = menu.indexOfChild(v);
            this.mDropCell = iIndexOfChild2;
            this.mDragCell = iIndexOfChild2;
            menu.setEditIndex(this.mDropCell);
        }
    }

    @Override // com.sec.android.app.twlauncher.DragController.DragListener
    public int getDragAnimationXOffset(View v) {
        if (v == null || !(v.getParent() instanceof AppShortcutZone)) {
            return getScrollX();
        }
        return 0;
    }

    void setLauncher(Launcher launcher) {
        this.mLauncher = launcher;
    }

    public void setAdapter(ApplicationsAdapter adapter) {
        if (this.mAdapter != null) {
            this.mAdapter.unregisterDataSetObserver(this.mDataSetObserver);
        }
        this.mAdapter = adapter;
        if (this.mAdapter != null) {
            this.mDataSetObserver = new AdapterDataSetObserver();
            this.mAdapter.registerDataSetObserver(this.mDataSetObserver);
            updateMenu();
        }
    }

    private AppMenu makeMenuView() {
        AppMenu menu = new AppMenu(getContext(), this.mOrientation);
        addView(menu, new ViewGroup.LayoutParams(-1, -1));
        if (this.mMode == 2) {
            menu.setBitmap(this.mDeleteIcon);
            menu.setEditBg(this.mEditMenuBg);
            menu.setEnabledChildAnimation(SCROLL_DOWN);
        } else {
            menu.setBitmap(null);
            menu.setEditBg(null);
            menu.setEnabledChildAnimation(false);
        }
        return menu;
    }

    public int getItemNumOfPage() {
        android.content.SharedPreferences prefs = getContext().getSharedPreferences(OpenWizardSettings.PREF_NAME, Context.MODE_PRIVATE);
        int cols = prefs.getInt(OpenWizardSettings.KEY_GRID_COLUMNS, 4);
        int rows = prefs.getInt(OpenWizardSettings.KEY_GRID_ROWS, 4);
        return cols * rows;
    }

    private AppMenu getEmptyPageView(int num) {
        int count = getChildCount();
        this.mTempPage = num;
        if (num >= count) {
            makeMenuView();
            num = count;
            this.mTempPage = count;
        } else {
            AppMenu page = (AppMenu) getChildAt(num);
            int itemNum = page.getChildCount();
            if (itemNum >= getItemNumOfPage()) {
                return getEmptyPageView(num + 1);
            }
        }
        return (AppMenu) getChildAt(num);
    }

    public View makeItemView(int index, ViewGroup parent) {
        Resources res = getResources();
        Configuration config = res.getConfiguration();
        int oldOrientation = -1;
        if (config.orientation != this.mOrientation) {
            oldOrientation = config.orientation;
            config.orientation = this.mOrientation;
            DisplayMetrics metrics = res.getDisplayMetrics();
            res.updateConfiguration(config, metrics);
        }
        View app = this.mAdapter.getView(index, null, parent);
        app.setFocusable(SCROLL_DOWN);
        app.setOnClickListener(this.mOnClickListener);
        app.setOnLongClickListener(this.mOnLongClickListener);
        if (oldOrientation != -1) {
            DisplayMetrics metrics2 = res.getDisplayMetrics();
            config.orientation = oldOrientation;
            res.updateConfiguration(config, metrics2);
        }
        return app;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMenu() {
        AppMenu page;
        AppMenu page2;
        ApplicationsAdapter adapter = this.mAdapter;
        if (adapter != null) {
            int appNum = this.mAdapter.getCount();
            int mode = this.mMode;
            Launcher launcher = this.mLauncher;
            AppShortcutZone appShortcutZone = launcher.getAppShortcutZone();
            removeAllViews();
            if (mode == 2) {
                appShortcutZone.setBitmap(this.mDeleteIcon);
                appShortcutZone.setEditBg(this.mEditTopBg);
                appShortcutZone.setEnabledChildAnimation(SCROLL_DOWN);
            } else {
                appShortcutZone.setBitmap(null);
                appShortcutZone.setEditBg(null);
                appShortcutZone.setEnabledChildAnimation(false);
            }
            appShortcutZone.changeApplicationsIcon();
            appShortcutZone.invalidate();
            if (appNum > 0) {
                ArrayList<ApplicationInfo> topApps = new ArrayList<>();
                if (mode == 1) {
                    ArrayList<ApplicationInfo> list = Launcher.getModel().getApplicationsList();
                    list.clear();
                    for (int i = 0; i < appNum; i++) {
                        ApplicationInfo info = adapter.getItem(i);
                        if (info.topNum != 65535) {
                            topApps.add(info);
                        } else {
                            list.add(info);
                        }
                    }
                    ListView listview = new ListView(getContext());
                    final ApplicationsListAdapter listadapter = new ApplicationsListAdapter(getContext(), list);
                    listadapter.sort(new LauncherModel.ApplicationInfoComparator());
                    listview.setAdapter((ListAdapter) listadapter);
                    addView(listview, new ViewGroup.LayoutParams(-1, -1));
                    listview.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.sec.android.app.twlauncher.MenuManager.2
                        @Override // android.widget.AdapterView.OnItemClickListener
                        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                            ApplicationInfo app = listadapter.getItem(position);
                            MenuManager.this.mLauncher.startActivitySafely(app.intent);
                        }
                    });
                    listview.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.sec.android.app.twlauncher.MenuManager.3
                        @Override // android.widget.AdapterView.OnItemLongClickListener
                        public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                            ApplicationInfo app = listadapter.getItem(position);
                            MenuManager.this.mDragger.startDrag(view, MenuManager.this, app, 2);
                            MenuManager.this.mLauncher.closeAllApplications();
                            return MenuManager.SCROLL_DOWN;
                        }
                    });
                    this.mCurrentScreen = 0;
                    scrollTo(0, 0);
                    appShortcutZone.clearApplications();
                    int size = topApps.size();
                    for (int i2 = 0; i2 < size; i2++) {
                        ApplicationInfo topInfo = topApps.get(i2);
                        appShortcutZone.updateApplication(topInfo, topInfo.topNum);
                    }
                    topApps.clear();
                    return;
                }
                if (mode == 2) {
                    adapter.setNotifyOnChange(false);
                    adapter.sort(new LauncherModel.TopApplicationInfoComparator(mode));
                }
                int maxItems = getItemNumOfPage();
                int currentPageIndex = 0;
                for (int i3 = 0; i3 < appNum; i3++) {
                    ApplicationInfo info2 = adapter.getItem(i3);
                    if (mode == 2) {
                        if (info2.editTopNum != 65535) {
                            topApps.add(info2);
                        } else {
                            page2 = getEmptyPageView(currentPageIndex);
                            if (page2.getChildCount() >= maxItems) {
                                currentPageIndex++;
                                page2 = getEmptyPageView(currentPageIndex);
                            }
                            info2.editPageNum = currentPageIndex;
                            info2.editCellNum = page2.getChildCount();
                            View app = makeItemView(i3, page2);
                            app.setTag(info2);
                            page2.addView(app);
                        }
                    } else if (info2.topNum != 65535) {
                        topApps.add(info2);
                    } else {
                        page = getEmptyPageView(currentPageIndex);
                        if (page.getChildCount() >= maxItems) {
                            currentPageIndex++;
                            page = getEmptyPageView(currentPageIndex);
                        }
                        info2.pageNum = currentPageIndex;
                        info2.cellNum = page.getChildCount();
                        info2.editPageNum = currentPageIndex;
                        info2.editCellNum = page.getChildCount();
                        info2.isUpdated = false;
                        View app2 = makeItemView(i3, page);
                        app2.setTag(info2);
                        page.addView(app2);
                    }
                }
                if (mode == 2) {
                    makeMenuView();
                }
                appShortcutZone.clearApplications();
                int size2 = topApps.size();
                for (int i4 = 0; i4 < size2; i4++) {
                    ApplicationInfo topInfo2 = topApps.get(i4);
                    if (mode == 2) {
                        appShortcutZone.updateApplication(topInfo2, topInfo2.editTopNum);
                    } else {
                        appShortcutZone.updateApplication(topInfo2, topInfo2.topNum);
                    }
                }
                topApps.clear();
                int pageNum = getChildCount();
                if (pageNum > 0) {
                    if (this.mCurrentScreen >= pageNum) {
                        this.mCurrentScreen = pageNum - 1;
                        scrollTo(this.mCurrentScreen * getWidth(), 0);
                    }
                } else {
                    this.mCurrentScreen = 0;
                    scrollTo(0, 0);
                }
                this.mLauncher.updateWorkspaceBadge();
            }
        }
    }

    int getDropScreen() {
        return this.mScroller.isFinished() ? this.mCurrentScreen : this.mNextScreen;
    }

    int getIndexOfCell(int x, int y) {
        AppMenu appMenu = (AppMenu) getChildAt(getDropScreen());
        int childWidth = appMenu.getChildWidth();
        int childHeight = appMenu.getChildHeight();
        int padding = appMenu.getLRPadding();
        Rect r = new Rect();
        getHitRect(r);
        r.top += appMenu.getTop();
        if (r.contains(x, y)) {
            int x2 = (x - r.left) - padding;
            int y2 = y - r.top;
            int cellX = x2 < 0 ? 0 : x2 / childWidth;
            int cellY = y2 / childHeight;
            if (cellX > 3) {
                cellX = 3;
            }
            if (cellY > 3) {
                cellY = 3;
            }
            return (cellY * 4) + cellX;
        }
        return -1;
    }

    void removeItem(View v) {
        int count = getChildCount();
        AppMenu menu = (AppMenu) v.getParent();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child == menu) {
                menu.removeView(v);
                return;
            }
        }
    }

    View addItem(View v, int index) {
        int screen = getDropScreen();
        ViewGroup menu = (AppMenu) getChildAt(screen);
        int count = menu.getChildCount();
        ApplicationInfo info = (ApplicationInfo) v.getTag();
        int pos = this.mAdapter.getPosition(info);
        if (pos < 0) {
            info = copyAdapterInfo(this.mAdapter, info);
            if (info == null) {
                return null;
            }
            pos = this.mAdapter.getPosition(info);
        }
        View addView = makeItemView(pos, menu);
        addView.setTag(info);
        if (count < index) {
            menu.addView(addView);
        } else {
            menu.addView(addView, index);
        }
        int count2 = menu.getChildCount();
        int maxItems = getItemNumOfPage();
        if (count2 > maxItems) {
            View shiftView = menu.getChildAt(count2 - 1);
            menu.removeView(shiftView);
            shiftItem(shiftView, screen + 1);
        }
        for (int i = 0; i < count2 && i < maxItems; i++) {
            View child = menu.getChildAt(i);
            ApplicationInfo app = (ApplicationInfo) child.getTag();
            app.editTopNum = LauncherModel.DEFAULT_NUMBER;
            app.editPageNum = screen;
            app.editCellNum = i;
        }
        return addView;
    }

    void shiftItem(View v) {
        shiftItem(v, getDropScreen());
    }

    void shiftItem(View v, int page) {
        ViewGroup menu;
        int pageCount = getChildCount();
        if (pageCount <= page) {
            menu = makeMenuView();
        } else {
            menu = (AppMenu) getChildAt(page);
        }
        ApplicationInfo info = (ApplicationInfo) v.getTag();
        int pos = this.mAdapter.getPosition(info);
        if (pos < 0) {
            info = copyAdapterInfo(this.mAdapter, info);
            if (info != null) {
                pos = this.mAdapter.getPosition(info);
            } else {
                return;
            }
        }
        View addView = makeItemView(pos, menu);
        addView.setTag(info);
        menu.addView(addView, 0);
        int count = menu.getChildCount();
        int maxItems2 = getItemNumOfPage();
        if (count > maxItems2) {
            View shiftView = menu.getChildAt(count - 1);
            menu.removeView(shiftView);
            shiftItem(shiftView, page + 1);
        }
        for (int i = 0; i < count && i < maxItems2; i++) {
            View child = menu.getChildAt(i);
            ApplicationInfo app = (ApplicationInfo) child.getTag();
            app.editTopNum = LauncherModel.DEFAULT_NUMBER;
            app.editPageNum = page;
            app.editCellNum = i;
        }
    }

    private ApplicationInfo copyAdapterInfo(ApplicationsAdapter adapter, ApplicationInfo info) {
        if (adapter == null || info == null) {
            return null;
        }
        ApplicationInfo adapterInfo = null;
        int adapterCount = adapter.getCount();
        for (int i = 0; i < adapterCount; i++) {
            ApplicationInfo adapterInfo2 = this.mAdapter.getItem(i);
            adapterInfo = adapterInfo2;
            if (adapterInfo.title.equals(info.title) && adapterInfo.intent.getComponent().flattenToString().equals(info.intent.getComponent().flattenToString())) {
                adapterInfo.topNum = info.topNum;
                adapterInfo.pageNum = info.pageNum;
                adapterInfo.cellNum = info.cellNum;
                adapterInfo.editTopNum = info.editTopNum;
                adapterInfo.editPageNum = info.editPageNum;
                adapterInfo.editCellNum = info.editCellNum;
                break;
            }
        }
        return adapterInfo;
    }

    @Override // com.sec.android.app.twlauncher.DragScroller
    public void scrollLeft() {
        if (this.mNextScreen == -1 && this.mCurrentScreen >= 0 && this.mScroller.isFinished()) {
            snapToScreen(this.mCurrentScreen - 1);
        }
    }

    @Override // com.sec.android.app.twlauncher.DragScroller
    public void scrollRight() {
        if (this.mNextScreen == -1 && this.mCurrentScreen <= getChildCount() - 1 && this.mScroller.isFinished()) {
            snapToScreen(this.mCurrentScreen + 1);
        }
    }

    class AdapterDataSetObserver extends DataSetObserver {
        AdapterDataSetObserver() {
        }

        @Override // android.database.DataSetObserver
        public void onChanged() {
            MenuManager.this.updateMenu();
            if (MenuManager.this.mMode != 2) {
                MenuManager.this.stopUpdateDB();
                MenuManager.this.startUpdateDB();
            }
        }

        @Override // android.database.DataSetObserver
        public void onInvalidated() {
            MenuManager.this.updateMenu();
        }
    }

    public static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.sec.android.app.twlauncher.MenuManager.SavedState.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel in) {
                return new SavedState(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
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

        private SavedState(Parcel in) {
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

    void testAutoScroll() {
        int nextscreen;
        int count = getChildCount();
        if (count > 1) {
            int nextscreen2 = this.mCurrentScreen;
            if (nextscreen2 == 0) {
                nextscreen = 1;
            } else {
                nextscreen = nextscreen2 - 1;
            }
            snapToScreen(nextscreen);
        }
    }

    public void stopUpdateDB() {
        if (this.mUpdateDBTask != null && this.mUpdateDBTask.getStatus() == AsyncTask.Status.RUNNING) {
            this.mUpdateDBTask.cancel(SCROLL_DOWN);
        }
    }

    public void startUpdateDB() {
        this.mUpdateDBTask = new UpdateDBTask();
        this.mUpdateDBTask.execute(this.mAdapter);
    }

    private class UpdateDBTask extends AsyncTask<ApplicationsAdapter, Void, Void> {
        private UpdateDBTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(ApplicationsAdapter... adapters) {
            if (adapters == null) {
                return null;
            }
            ApplicationsAdapter adapter = adapters[0];
            int count = adapter.getCount();
            for (int i = 0; i < count && !isCancelled(); i++) {
                ApplicationInfo info = adapter.getItem(i);
                if (info != null && !info.isUpdated) {
                    LauncherModel.updateAppToDatabase(MenuManager.this.getContext(), info);
                }
            }
            return isCancelled() ? null : null;
        }
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
        int screen = indexOfChild(child);
        int currentScreen = getWhichScreen();
        if (screen == currentScreen && this.mScroller.isFinished()) {
            return false;
        }
        snapToScreen(screen);
        return SCROLL_DOWN;
    }

    @Override // android.view.ViewGroup
    protected boolean onRequestFocusInDescendants(int direction, Rect previouslyFocusedRect) {
        int focusableScreen;
        if (getChildCount() > 0) {
            if (this.mNextScreen != -1) {
                focusableScreen = this.mNextScreen;
            } else {
                focusableScreen = this.mCurrentScreen;
            }
            View child = getChildAt(focusableScreen);
            if (child != null) {
                child.requestFocus(direction, previouslyFocusedRect);
                return false;
            }
            return false;
        }
        return false;
    }

    @Override // android.view.ViewGroup, android.view.View
    public void addFocusables(ArrayList<View> views, int direction, int focusableMode) {
        int childCount = getChildCount();
        if (childCount > 1) {
            int currentScreen = getWhichScreen();
            getChildAt(currentScreen).addFocusables(views, direction);
            if (direction == 17) {
                if (currentScreen > 0) {
                    getChildAt(currentScreen - 1).addFocusables(views, direction);
                    return;
                } else {
                    if (currentScreen == 0) {
                        getChildAt(childCount - 1).addFocusables(views, direction);
                        return;
                    }
                    return;
                }
            }
            if (direction == 66) {
                if (currentScreen < childCount - 1) {
                    getChildAt(currentScreen + 1).addFocusables(views, direction);
                    return;
                } else {
                    if (currentScreen == childCount - 1) {
                        getChildAt(0).addFocusables(views, direction);
                        return;
                    }
                    return;
                }
            }
            return;
        }
        super.addFocusables(views, direction, focusableMode);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchUnhandledMove(View focused, int direction) {
        int childCount = getChildCount();
        if (childCount > 1) {
            if (direction == 17) {
                if (this.mCurrentScreen == 0) {
                    snapToScreen(-1);
                    return SCROLL_DOWN;
                }
            } else if (direction == 66 && this.mCurrentScreen == childCount - 1) {
                snapToScreen(childCount);
                return SCROLL_DOWN;
            }
        }
        return super.dispatchUnhandledMove(focused, direction);
    }

    void resume() {
        int count = getChildCount();
        int screen = this.mCurrentScreen;
        if (count > 1) {
            if (screen < 0) {
                screen = count - 1;
                this.mCurrentScreen = screen;
            } else if (screen >= count) {
                screen = 0;
                this.mCurrentScreen = 0;
            }
        }
        this.mNextScreen = -1;
        int width = getWidth();
        if (width != 0) {
            Scroller scroller = this.mScroller;
            if (scroller != null && !scroller.isFinished()) {
                scroller.abortAnimation();
            }
            scrollTo(screen * width, 0);
        }
    }

    private void addBlankPage() {
        int pageCount;
        if (this.mMode == 2 && (pageCount = getChildCount()) != 0) {
            ViewGroup lastPage = (ViewGroup) getChildAt(pageCount - 1);
            int itemCount = lastPage.getChildCount();
            if (itemCount == 1) {
                makeMenuView();
            }
        }
    }
}
