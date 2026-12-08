package com.sec.android.app.twlauncher;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Scroller;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class HomeScreenEdit extends FrameLayout implements View.OnClickListener {
    private static final int ANIMATION_TIME = 300;
    private static final int DELETE_IMAGE_PADDING = 6;
    private static final float DRAW_SCALE_REVISE = 0.04f;
    private static final int INVALID_VALUE = -1;
    private static final int SCROLL_DELAY = 400;
    private static final int SCROLL_LEFT = 0;
    private static final int SCROLL_RIGHT = 1;
    private static final int SCROLL_ZONE = 60;
    private static final int TOUCH_STATE_DRAGGING = 2;
    private static final int TOUCH_STATE_REST = 0;
    private static final int TOUCH_STATE_SCROLLING = 1;
    private static final int VELOCITY_UNIT = 500;
    private ImageButton mCenterBtn;
    private int mCurrentItemIndex;
    private Drawable mDeleteIconDrawable;
    private int mDragIndex;
    private View mDragView;
    private boolean mEnableDeleteIcon;
    private int mFirstItemIndex;
    private int mIconRightOffset;
    private int mIconTopOffset;
    private boolean mIsDragSweep;
    private boolean mIsSingleTap;
    private int mItemCountOfScreen;
    private int mItemGap;
    private int mItemHeight;
    private int mItemWidth;
    private View mLastDrawView;
    private float mLastMotionX;
    private float mLastMotionY;
    private int mLastScrollX;
    Launcher mLauncer;
    private Launcher mLauncher;
    private ImageButton mLeftBtn;
    private int mLeftMargin;
    private int mMaximumVelocity;
    private int mMinimumVelocity;
    private int mNextItemIndex;
    private PageIndicator mPageIndicator;
    private Rect[] mPageIndicatorArea;
    private int mPageIndicatorGap;
    private Drawable mPageIndicatorLarge;
    private int mPageIndicatorLeft;
    private Drawable mPageIndicatorMiddle;
    private Drawable mPageIndicatorSmall;
    private int mPageIndicatorTop;
    private int mRealItemWidth;
    private ImageButton mRightBtn;
    private ScrollRunnable mScrollRunnable;
    private int mScrollZone;
    private Scroller mScroller;
    private int mTextSize;
    private Rect mTmpRect;
    private int mTopOffset;
    private int mTouchSlop;
    private int mTouchState;
    private int mTouchedPageIndicatorIndex;
    private VelocityTracker mVelocityTracker;

    public HomeScreenEdit(Context context) {
        this(context, null);
    }

    public HomeScreenEdit(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public HomeScreenEdit(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mScrollZone = SCROLL_ZONE;
        this.mTouchState = 0;
        this.mScrollRunnable = new ScrollRunnable();
        this.mPageIndicatorArea = new Rect[7];
        this.mNextItemIndex = -1;
        this.mTmpRect = new Rect();
        init();
    }

    private void init() {
        Context context = getContext();
        this.mScroller = new Scroller(context, new DecelerateInterpolator());
        Resources res = getResources();
        ViewConfiguration configuration = ViewConfiguration.get(context);
        this.mTouchSlop = configuration.getScaledTouchSlop();
        this.mMaximumVelocity = configuration.getScaledMaximumFlingVelocity();
        this.mMinimumVelocity = configuration.getScaledMinimumFlingVelocity();
        this.mDragIndex = -1;
        this.mDeleteIconDrawable = res.getDrawable(R.drawable.homescreen_menu_delete_02);
        this.mItemGap = res.getDimensionPixelSize(R.dimen.homescreenedit_gap);
        this.mItemWidth = res.getDimensionPixelSize(R.dimen.homescreenedit_item_bg_width);
        this.mItemHeight = res.getDimensionPixelSize(R.dimen.homescreenedit_item_bg_height);
        this.mTopOffset = res.getDimensionPixelSize(R.dimen.homescreenedit_top_offset);
        this.mLeftMargin = res.getDimensionPixelSize(R.dimen.homescreenedit_left_margin);
        this.mPageIndicatorSmall = res.getDrawable(R.drawable.homescreen_menu_page_focus_small);
        this.mPageIndicatorMiddle = res.getDrawable(R.drawable.homescreen_menu_page_focus_middle);
        this.mPageIndicatorLarge = res.getDrawable(R.drawable.homescreen_menu_page_focus_large);
        this.mPageIndicatorTop = res.getDimensionPixelSize(R.dimen.workspace_pageindicator_top);
        this.mPageIndicatorGap = res.getDimensionPixelSize(R.dimen.pageindicator_gap1);
        this.mRealItemWidth = res.getDimensionPixelSize(R.dimen.cell_width) * 4;
        this.mPageIndicatorSmall.setBounds(0, 0, this.mPageIndicatorSmall.getIntrinsicWidth(), this.mPageIndicatorSmall.getIntrinsicHeight());
        this.mPageIndicatorMiddle.setBounds(0, 0, this.mPageIndicatorMiddle.getIntrinsicWidth(), this.mPageIndicatorMiddle.getIntrinsicHeight());
        this.mPageIndicatorLarge.setBounds(0, 0, this.mPageIndicatorLarge.getIntrinsicWidth(), this.mPageIndicatorLarge.getIntrinsicHeight());
        for (int i = 0; i < 7; i++) {
            this.mPageIndicatorArea[i] = new Rect();
        }
        this.mTextSize = res.getDimensionPixelSize(R.dimen.pageindicator_fontsize);
        this.mIconTopOffset = res.getDimensionPixelSize(R.dimen.homescreenedit_delete_icon_top_offset);
        this.mIconRightOffset = res.getDimensionPixelSize(R.dimen.homescreenedit_delete_icon_right_offset);
        this.mScrollZone = (int) (60.0f * res.getDisplayMetrics().density);
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int widthMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(this.mItemWidth, 1073741824);
        int heightMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(this.mItemHeight, 1073741824);
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            getChildAt(i).measure(widthMeasureSpec2, heightMeasureSpec2);
        }
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int count = getChildCount();
        if (count > 0) {
            this.mItemCountOfScreen = getMeasuredWidth() / (this.mItemWidth + this.mItemGap);
            int childLeft = this.mLeftMargin + ((this.mItemWidth + this.mItemGap) * getMarginItemCount());
            int childTop = this.mTopOffset;
            boolean isScroll = false;
            boolean changedFirstIndex = false;
            int currentIndex = this.mCurrentItemIndex;
            int firstIndex = this.mFirstItemIndex;
            setCurrentIndex(currentIndex);
            if (firstIndex != -1 && firstIndex != this.mFirstItemIndex) {
                changedFirstIndex = true;
            }
            if (currentIndex != this.mCurrentItemIndex) {
                isScroll = true;
            }
            Rect r = this.mTmpRect;
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child.getVisibility() != 8) {
                    int childWidth = child.getMeasuredWidth();
                    int childHeight = child.getMeasuredHeight();
                    child.getHitRect(r);
                    if (!r.isEmpty()) {
                        if (r.left != childLeft || r.top != childTop) {
                            if (isScroll || changedFirstIndex) {
                                child.layout(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                            } else {
                                ScreenInfo info = (ScreenInfo) child.getTag();
                                r.set(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                                info.ani.start(child, r);
                            }
                        } else if (isScroll) {
                            child.layout(childLeft - (this.mItemGap + childWidth), childTop, childLeft - this.mItemGap, childTop + childHeight);
                            ScreenInfo info2 = (ScreenInfo) child.getTag();
                            r.set(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                            info2.ani.start(child, r);
                        } else {
                            child.layout(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                        }
                    } else {
                        child.layout(childLeft, childTop, childLeft + childWidth, childTop + childHeight);
                    }
                    childLeft += this.mItemGap + childWidth;
                }
            }
            initPageIndicator();
        }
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
        int indicatorTotalWidth = (indicatorWidth * pageCount) + (this.mPageIndicatorGap * (pageCount > 0 ? pageCount - 1 : 0));
        this.mPageIndicatorLeft = (getWidth() - indicatorTotalWidth) / 2;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int action = ev.getAction();
        if (action == 2 && this.mTouchState != 0) {
            return true;
        }
        float x = ev.getX();
        float y = ev.getY();
        switch (action) {
            case 0:
                this.mLastMotionX = x;
                this.mLastMotionY = y;
                if (this.mScroller.isFinished()) {
                    this.mTouchState = 0;
                    if (isTouchedDragItem((int) x, (int) y)) {
                        this.mTouchState = 2;
                    } else {
                        if (checkDeleteZone(((int) x) + getScrollX(), ((int) y) + getScrollY()) != -1) {
                            return true;
                        }
                        int pageIndicatorArea = getPageIndicatorArea(getScrollX() + ((int) x), getScrollY() + ((int) y));
                        this.mTouchedPageIndicatorIndex = pageIndicatorArea;
                        if (pageIndicatorArea != -1) {
                            return true;
                        }
                    }
                } else {
                    this.mTouchState = 1;
                }
                break;
            case 1:
            case 3:
                this.mTouchState = 0;
                break;
            case 2:
                int xDiff = (int) Math.abs(x - this.mLastMotionX);
                int yDiff = (int) Math.abs(y - this.mLastMotionY);
                int touchSlop = this.mTouchSlop;
                boolean xMoved = xDiff > touchSlop;
                boolean yMoved = yDiff > touchSlop;
                if (xMoved || yMoved) {
                    if (xMoved) {
                        this.mTouchState = 1;
                    } else if (yMoved && getChildCount() > 1 && this.mDragView == null) {
                        this.mTouchState = 2;
                        this.mIsDragSweep = false;
                    }
                }
                break;
        }
        return this.mTouchState != 0;
    }

    /* JADX WARN: Code duplicated, block: B:49:0x018b  */
    /* JADX WARN: Code duplicated, block: B:51:0x0198  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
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
                    this.mIsSingleTap = false;
                } else {
                    this.mIsSingleTap = true;
                }
                this.mLastMotionX = x;
                this.mLastMotionY = y;
                break;
            case 1:
                removeCallbacks(this.mScrollRunnable);
                if (this.mTouchState == 1) {
                    VelocityTracker velocityTracker = this.mVelocityTracker;
                    velocityTracker.computeCurrentVelocity(1000, this.mMaximumVelocity);
                    int velocityX = (int) velocityTracker.getXVelocity();
                    if (velocityX > 500 || velocityX < -500) {
                        int diff = velocityX / 500;
                        snap(this.mFirstItemIndex - diff, -1);
                    } else {
                        snapToDestination();
                    }
                } else if (this.mTouchState == 2) {
                    VelocityTracker velocityTracker2 = this.mVelocityTracker;
                    velocityTracker2.computeCurrentVelocity(1000, this.mMaximumVelocity);
                    int velocityY = (int) velocityTracker2.getYVelocity();
                    if (!this.mIsDragSweep && velocityY > this.mMinimumVelocity * 5) {
                        View v = this.mDragView;
                        if (v != null) {
                            this.mIsDragSweep = true;
                            ScreenInfo info = (ScreenInfo) this.mDragView.getTag();
                            Rect r = this.mTmpRect;
                            int index = this.mDragIndex;
                            if (index >= getChildCount()) {
                                int index2 = getChildCount() - 1;
                            }
                            int left = this.mLeftMargin + ((this.mItemWidth + this.mItemGap) * getMarginItemCount()) + ((this.mItemWidth + this.mItemGap) * this.mCurrentItemIndex);
                            r.set(left, getHeight() - this.mScrollZone, v.getWidth() + left, (getHeight() - this.mScrollZone) + v.getHeight());
                            info.ani.start(this.mDragView, r);
                        }
                    } else {
                        drop();
                    }
                } else if (this.mIsSingleTap) {
                    click((int) x, (int) y);
                }
                this.mVelocityTracker.recycle();
                this.mVelocityTracker = null;
                this.mTouchState = 0;
                break;
            case 2:
                int deltaX = (int) (this.mLastMotionX - x);
                int deltaY = (int) (this.mLastMotionY - y);
                int touchSlop = this.mTouchSlop;
                boolean xMoved = Math.abs(deltaX) > touchSlop;
                boolean yMoved = Math.abs(deltaY) > touchSlop;
                if (xMoved && this.mTouchState == 0) {
                    this.mTouchState = 1;
                }
                if (xMoved || yMoved || this.mTouchState != 0) {
                    this.mIsSingleTap = false;
                }
                if (this.mTouchState == 1) {
                    scroll(deltaX, 0);
                    this.mLastMotionX = x;
                } else if (this.mTouchState == 2) {
                    if (this.mDragView == null) {
                        this.mLastDrawView = null;
                        int count = getChildCount();
                        int touchX = getScrollX() + ((int) this.mLastMotionX);
                        int touchY = getScrollY() + ((int) this.mLastMotionY);
                        Rect r2 = this.mTmpRect;
                        for (int i = 0; i < count; i++) {
                            View child = getChildAt(i);
                            child.getHitRect(r2);
                            if (r2.contains(touchX, touchY) && child.getLeft() > getScrollX() && child.getRight() < getScrollX() + getWidth()) {
                                this.mDragView = child;
                                this.mDragIndex = i;
                                if (this.mDragView == null) {
                                    this.mTouchState = 0;
                                } else {
                                    drag(this.mDragView);
                                }
                            }
                            break;
                        }
                        if (this.mDragView == null) {
                            this.mTouchState = 0;
                        } else {
                            drag(this.mDragView);
                        }
                    } else {
                        dragChild(this.mDragView, -deltaX, -deltaY);
                        this.mLastMotionX = x;
                        this.mLastMotionY = y;
                        if (x < this.mScrollZone) {
                            this.mScrollRunnable.setDirection(0);
                            postDelayed(this.mScrollRunnable, 400L);
                        } else if (x > getWidth() - this.mScrollZone) {
                            this.mScrollRunnable.setDirection(1);
                            postDelayed(this.mScrollRunnable, 400L);
                        } else {
                            removeCallbacks(this.mScrollRunnable);
                        }
                    }
                }
                break;
            case 3:
                this.mTouchState = 0;
                break;
        }
        return true;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        int count = getChildCount();
        int width = getWidth();
        int height = getHeight();
        long drawingTime = getDrawingTime();
        if (width != 0 && height != 0) {
            drawPageIndicator(canvas);
            if (isEndAnimations()) {
                this.mLastDrawView = null;
                this.mEnableDeleteIcon = true;
            } else {
                this.mEnableDeleteIcon = false;
            }
            if (this.mDragView != null) {
                for (int i = 0; i < count; i++) {
                    View child = getChildAt(i);
                    if (child != this.mDragView) {
                        drawChild(canvas, child, drawingTime);
                    }
                }
                dragChild(this.mDragView, getScrollX() - this.mLastScrollX, 0);
                drawChild(canvas, this.mDragView, drawingTime);
                this.mLastScrollX = getScrollX();
                return;
            }
            for (int i2 = 0; i2 < count; i2++) {
                View child2 = getChildAt(i2);
                if (child2 != this.mLastDrawView) {
                    drawChild(canvas, child2, drawingTime);
                }
            }
            if (this.mLastDrawView != null) {
                drawChild(canvas, this.mLastDrawView, drawingTime);
            }
        }
    }

    @Override // android.view.ViewGroup
    protected boolean drawChild(Canvas canvas, View view, long drawingTime) {
        boolean ret = super.drawChild(canvas, view, drawingTime);
        Object tag = view.getTag();
        if (tag != null && (tag instanceof ScreenInfo)) {
            if (this.mLauncher != null) {
                ScreenInfo info = (ScreenInfo) tag;
                View child = this.mLauncher.getWorkspace().getChildAt(info.screenNum);
                if (child != null) {
                    canvas.save();
                    float scale = (view.getWidth() / this.mRealItemWidth) - DRAW_SCALE_REVISE;
                    int leftOffset = (view.getWidth() - ((int) (this.mRealItemWidth * scale))) / 2;
                    canvas.translate(view.getLeft() + leftOffset, view.getTop());
                    canvas.scale(scale, scale);
                    child.draw(canvas);
                    canvas.restore();
                }
            }
            if (this.mEnableDeleteIcon && this.mDeleteIconDrawable != null && this.mDragView == null && getChildCount() > 1) {
                ScreenInfo info2 = (ScreenInfo) view.getTag();
                if (info2 != null && view.getLeft() > getScrollX() && view.getRight() < getScrollX() + getWidth()) {
                    int left = (view.getRight() - this.mDeleteIconDrawable.getIntrinsicWidth()) + this.mIconRightOffset;
                    int top = view.getTop() + this.mIconTopOffset;
                    this.mDeleteIconDrawable.setBounds(left, top, this.mDeleteIconDrawable.getIntrinsicWidth() + left, this.mDeleteIconDrawable.getIntrinsicHeight() + top);
                    this.mDeleteIconDrawable.draw(canvas);
                }
            }
        }
        return ret;
    }

    @Override // android.view.View
    public void computeScroll() {
        if (this.mScroller.computeScrollOffset()) {
            scrollTo(this.mScroller.getCurrX(), this.mScroller.getCurrY());
            postInvalidate();
        } else if (this.mNextItemIndex != -1) {
            this.mFirstItemIndex = Math.max(0, Math.min(this.mNextItemIndex, getChildCount() + 1));
            this.mCurrentItemIndex = this.mFirstItemIndex;
            if (this.mItemCountOfScreen / 2 == 0) {
                this.mCurrentItemIndex--;
            }
            this.mNextItemIndex = -1;
        }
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

    private void scroll(int deltaX, int deltaY) {
        int availableToScroll;
        if (deltaX < 0) {
            if (getScrollX() > 0) {
                scrollBy(Math.max(-getScrollX(), deltaX), 0);
            }
        } else if (deltaX > 0 && (availableToScroll = (getScrollWidth() - getScrollX()) - ((this.mItemWidth + this.mItemGap) * this.mItemCountOfScreen)) > 0 && getChildCount() >= 1) {
            scrollBy(Math.min(availableToScroll, deltaX), 0);
        }
    }

    private int checkDeleteZone(int x, int y) {
        int count = getChildCount();
        if (count <= 1 || !this.mEnableDeleteIcon) {
            return -1;
        }
        int startIndex = this.mFirstItemIndex - 1;
        Rect r = new Rect();
        int width = this.mDeleteIconDrawable.getIntrinsicWidth();
        int height = this.mDeleteIconDrawable.getIntrinsicHeight();
        for (int i = startIndex; i < this.mItemCountOfScreen + startIndex && i < count; i++) {
            if (i >= 0) {
                View v = getChildAt(i);
                ScreenInfo info = (ScreenInfo) v.getTag();
                if (info != null) {
                    r.left = (v.getRight() - width) - 6;
                    r.right = v.getRight() + width + 6;
                    r.top = v.getTop() - 6;
                    r.bottom = v.getTop() + height + 6;
                    if (r.contains(x, y)) {
                        return i;
                    }
                } else {
                    continue;
                }
            }
        }
        return -1;
    }

    private void click(int x, int y) {
        int touchX = getScrollX() + x;
        int touchY = getScrollY() + y;
        if (this.mDragView == null) {
            int index = checkDeleteZone(touchX, touchY);
            if (index != -1) {
                View v = getChildAt(index);
                Object tag = v.getTag();
                if (tag != null) {
                    ScreenInfo info = (ScreenInfo) v.getTag();
                    if (info.screenNum != -1) {
                        ViewGroup vg = (ViewGroup) this.mLauncher.getWorkspace().getChildAt(info.screenNum);
                        if (vg.getChildCount() > 0) {
                            this.mLauncher.showHomeScreenEditDelete(index);
                            return;
                        }
                    }
                }
                removeScreen(index);
                playSoundEffect(0);
                return;
            }
            int index2 = getPageIndicatorArea(getScrollX() + x, getScrollY() + y);
            if (index2 != -1 && index2 == this.mTouchedPageIndicatorIndex) {
                int firstIndex = index2;
                if (this.mItemCountOfScreen / 2 == 0) {
                    firstIndex++;
                }
                snap(firstIndex);
            }
        }
    }

    void removeScreen(int index) {
        removeViewAt(index);
        int count = getChildCount();
        if (count < 7) {
            setVisibilityButtons(true);
        } else {
            setVisibilityButtons(false);
        }
    }

    void addScreen(int index) {
        int count = getChildCount();
        if (count < 7) {
            if (index < 0) {
                index = 0;
            } else if (index > count) {
                index = count;
            }
            if (this.mFirstItemIndex == 0 && index == 0 && this.mItemCountOfScreen / 2 != 0) {
                this.mCurrentItemIndex = 1;
            }
            makeScreen(index);
            int newcount = getChildCount();
            if (newcount >= 7) {
                setVisibilityButtons(false);
            } else {
                setVisibilityButtons(true);
            }
        }
    }

    int getPageIndicatorArea(int x, int y) {
        if (this.mPageIndicator == null) {
            return -1;
        }
        return this.mPageIndicator.getPageTouchArea(x, y);
    }

    private void drag(View v) {
        this.mTouchState = 2;
        this.mLastScrollX = getScrollX();
        removeView(v);
        setVisibilityButtons(false);
    }

    private void drop() {
        if (this.mDragView != null) {
            int lastX = getScrollX() + ((int) this.mLastMotionX);
            int childCount = getChildCount();
            int addIndex = -1;
            for (int i = 0; i < childCount; i++) {
                View child = getChildAt(i);
                int childLeft = child.getLeft();
                if (((this.mItemWidth + this.mItemGap) / 2) + childLeft > lastX) {
                    addIndex = i;
                    break;
                }
            }
            if (addIndex == -1) {
                addIndex = childCount;
            }
            if (this.mFirstItemIndex == 0 && addIndex == 0 && this.mItemCountOfScreen / 2 != 0) {
                this.mCurrentItemIndex = 1;
            }
            addView(this.mDragView, addIndex);
            this.mLastDrawView = this.mDragView;
            this.mDragView = null;
            this.mDragIndex = -1;
            if (getChildCount() >= 7) {
                setVisibilityButtons(false);
            } else {
                setVisibilityButtons(true);
            }
        }
    }

    private void dragChild(View v, int deltaX, int deltaY) {
        v.layout(v.getLeft() + deltaX, v.getTop() + deltaY, v.getRight() + deltaX, v.getBottom() + deltaY);
        invalidate();
    }

    private boolean isTouchedDragItem(int x, int y) {
        if (this.mDragView != null) {
            Rect r = this.mTmpRect;
            this.mDragView.getHitRect(r);
            if (r.contains(getScrollX() + x, getScrollY() + y)) {
                return true;
            }
        }
        return false;
    }

    void initScreen(int screenCount) {
        removeAllViews();
        for (int i = 0; i < screenCount; i++) {
            View v = makeScreen(i);
            ((ScreenInfo) v.getTag()).screenNum = i;
        }
        if (screenCount < 7) {
            setVisibilityButtons(true);
        } else {
            setVisibilityButtons(false);
        }
    }

    void setLauncher(Launcher launcher) {
        this.mLauncher = launcher;
        this.mLeftBtn = (ImageButton) launcher.getDragLayer().findViewById(R.id.homescreen_edit_leftbtn);
        this.mRightBtn = (ImageButton) launcher.getDragLayer().findViewById(R.id.homescreen_edit_rightbtn);
        this.mCenterBtn = (ImageButton) launcher.getDragLayer().findViewById(R.id.homescreen_edit_centerbtn);
        initButton(this.mLeftBtn);
        initButton(this.mRightBtn);
        initButton(this.mCenterBtn);
    }

    private void initButton(ImageButton btn) {
        if (btn != null) {
            btn.setOnClickListener(this);
        }
    }

    private void setVisibilityButtons(boolean visible) {
        setVisibilityButton(this.mLeftBtn, visible);
        setVisibilityButton(this.mRightBtn, visible);
        setVisibilityButton(this.mCenterBtn, visible);
    }

    private void setVisibilityButton(ImageButton btn, boolean visible) {
        if (btn != null) {
            if (visible) {
                btn.setVisibility(0);
            } else {
                btn.setVisibility(8);
            }
        }
    }

    int getCurrentIndex() {
        return this.mCurrentItemIndex;
    }

    void setCurrentIndex(int index) {
        int count = getChildCount();
        this.mCurrentItemIndex = index;
        if (this.mCurrentItemIndex <= 0) {
            this.mCurrentItemIndex = 0;
        } else if (this.mCurrentItemIndex > count - 1) {
            this.mCurrentItemIndex = count - 1;
        }
        int firstIndex = -1;
        if (this.mItemCountOfScreen != 0) {
            firstIndex = this.mCurrentItemIndex;
            if (this.mItemCountOfScreen / 2 == 0) {
                firstIndex++;
            }
        }
        setFirstItemIndex(firstIndex);
    }

    void open() {
        setVisibility(0);
    }

    void close() {
        setVisibility(4);
        setVisibilityButtons(false);
        this.mDragView = null;
        this.mDragIndex = -1;
    }

    boolean isOpened() {
        return getVisibility() == 0;
    }

    void save() {
        if (this.mDragView == null) {
            ArrayList<Integer> editedList = new ArrayList<>();
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                ScreenInfo info = (ScreenInfo) child.getTag();
                editedList.add(Integer.valueOf(info.screenNum));
            }
            this.mLauncher.completeHomeScreenEdit(editedList, this.mCurrentItemIndex);
        }
    }

    private void setFirstItemIndex(int index) {
        this.mFirstItemIndex = index;
        if (index != -1) {
            scrollTo((this.mItemWidth + this.mItemGap) * index, 0);
        }
    }

    private View makeScreen() {
        return makeScreen(getChildCount());
    }

    private View makeScreen(int index) {
        View v = new View(getContext());
        v.setBackgroundResource(R.drawable.homescreen_menu_page_edit_bg02);
        addView(v, index);
        v.setClickable(true);
        ScreenInfo info = new ScreenInfo();
        v.setTag(info);
        return v;
    }

    private int getWhichScreen() {
        int screenWidth = this.mItemWidth + this.mItemGap;
        int scrollX = getScrollX();
        int whichScreen = ((screenWidth / 2) + scrollX) / screenWidth;
        if (this.mItemCountOfScreen == 1) {
            whichScreen--;
        }
        if (whichScreen < 0) {
            return 0;
        }
        return whichScreen >= getChildCount() - 1 ? getChildCount() - 1 : whichScreen;
    }

    private int getMarginItemCount() {
        int marginItemCount = this.mItemCountOfScreen / 2;
        if (marginItemCount == 0) {
            return 1;
        }
        return marginItemCount;
    }

    private int getScrollWidth() {
        int count = getChildCount();
        if (count <= 0) {
            return 0;
        }
        int width = (this.mItemWidth + this.mItemGap) * ((getMarginItemCount() * 2) + count);
        return width;
    }

    private void snapToDestination() {
        int screenWidth = this.mItemWidth + this.mItemGap;
        int index = (getScrollX() + (screenWidth / 2)) / screenWidth;
        snap(index);
    }

    private void snap(int index) {
        snap(index, 300);
    }

    private void snap(int index, int duration) {
        int screenWidth = this.mItemWidth + this.mItemGap;
        int maxIndex = (getScrollWidth() - (this.mItemCountOfScreen * screenWidth)) / screenWidth;
        int index2 = Math.max(0, Math.min(index, maxIndex));
        this.mNextItemIndex = index2;
        int newX = index2 * screenWidth;
        int delta = newX - getScrollX();
        if (duration == -1 && (duration = Math.abs(delta)) < 300) {
            duration = 300;
        }
        this.mScroller.startScroll(getScrollX(), 0, delta, 0, duration);
        invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scrollLeft() {
        if (this.mNextItemIndex == -1 && this.mScroller.isFinished()) {
            snap(this.mFirstItemIndex - 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scrollRight() {
        if (this.mNextItemIndex == -1 && this.mScroller.isFinished()) {
            snap(this.mFirstItemIndex + 1);
        }
    }

    private boolean isEndAnimations() {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            ScreenInfo info = (ScreenInfo) child.getTag();
            if (!info.ani.isEnd()) {
                return false;
            }
        }
        return true;
    }

    private class ScrollRunnable implements Runnable {
        private int mDirection;

        ScrollRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (this.mDirection == 0) {
                HomeScreenEdit.this.scrollLeft();
            } else {
                HomeScreenEdit.this.scrollRight();
            }
        }

        void setDirection(int direction) {
            this.mDirection = direction;
        }
    }

    private class ScreenInfo {
        Animate ani;
        int screenNum = -1;

        ScreenInfo() {
            this.ani = new Animate();
        }
    }

    private class Animate implements Runnable {
        private Rect mRect = new Rect();
        private Scroller mScroller;
        private View mTargetView;

        Animate() {
            this.mScroller = new Scroller(HomeScreenEdit.this.getContext(), new DecelerateInterpolator());
        }

        public void start(View target, Rect nextRect) {
            stop();
            this.mTargetView = target;
            Rect r = this.mRect;
            target.getHitRect(r);
            this.mScroller.startScroll(r.left, r.top, nextRect.left - r.left, nextRect.top - r.top, 300);
            HomeScreenEdit.this.post(this);
        }

        public void stop() {
            HomeScreenEdit.this.removeCallbacks(this);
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
                HomeScreenEdit.this.invalidate();
                HomeScreenEdit.this.post(this);
            } else {
                target.layout(x, y, target.getWidth() + x, target.getHeight() + y);
                HomeScreenEdit.this.invalidate();
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        if (v == this.mLeftBtn) {
            addScreen(this.mCurrentItemIndex);
        } else if (v == this.mRightBtn) {
            addScreen(this.mCurrentItemIndex + 1);
        } else if (v == this.mCenterBtn) {
            addScreen(this.mCurrentItemIndex);
        }
    }
}
