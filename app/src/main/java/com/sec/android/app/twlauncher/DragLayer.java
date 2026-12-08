package com.sec.android.app.twlauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.os.Vibrator;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public class DragLayer extends FrameLayout implements DragController {
    private static final int ANIMATION_SCALE_UP_DURATION = 110;
    private static final int ANIMATION_STATE_DONE = 3;
    private static final int ANIMATION_STATE_RUNNING = 2;
    private static final int ANIMATION_STATE_STARTING = 1;
    private static final int ANIMATION_TYPE_SCALE = 1;
    private static final boolean DEBUG = false;
    private static final float DRAG_SCALE = 1.1f;
    private static final float DRAG_SCALE_WIDGET = 1.05f;
    private static final String LOG_TAG = "DragLayer";
    private static final boolean PROFILE_DRAWING_DURING_DRAG = false;
    private static final int SCROLL_DELAY = 600;
    private static final int SCROLL_LEFT = 0;
    private static final int SCROLL_OUTSIDE_ZONE = 0;
    private static final int SCROLL_RIGHT = 1;
    private static final int SCROLL_WAITING_IN_ZONE = 1;
    static final int SCROLL_ZONE = 50;
    private static final int VIBRATE_DURATION = 35;
    private int mAnimationDuration;
    private float mAnimationFrom;
    private long mAnimationStartTime;
    private int mAnimationState;
    private float mAnimationTo;
    private int mAnimationType;
    private int mBitmapOffsetX;
    private int mBitmapOffsetY;
    private final Paint mDimPaint;
    private DragAnimation[] mDragAnimation;
    private Bitmap mDragBitmap;
    private Object mDragInfo;
    private DragScroller mDragMenuScroller;
    private Paint mDragPaint;
    private Rect mDragRect;
    private RectF mDragRegion;
    private DragScroller mDragScroller;
    private DragSource mDragSource;
    private boolean mDragging;
    private final int[] mDropCoordinates;
    private boolean mEnteredRegion;
    private View mIgnoredDropTarget;
    private InputMethodManager mInputMethodManager;
    private boolean mIsDragAnimation;
    private DropTarget mLastDropTarget;
    private float mLastMotionX;
    private float mLastMotionY;
    private DragController.DragListener mListener;
    private DragController.DragListener mMenuListener;
    private View mOriginator;
    private final Rect mRect;
    private ScrollRunnable mScrollRunnable;
    private int mScrollState;
    private boolean mShouldDrop;
    private float mTouchOffsetX;
    private float mTouchOffsetY;
    private final Paint mTrashPaint;
    private final Vibrator mVibrator;

    public DragLayer(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mDragging = false;
        this.mDragBitmap = null;
        this.mDragRect = new Rect();
        this.mRect = new Rect();
        this.mDropCoordinates = new int[2];
        this.mVibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        this.mScrollState = 0;
        this.mScrollRunnable = new ScrollRunnable();
        this.mDimPaint = new Paint();
        this.mTrashPaint = new Paint();
        this.mAnimationState = 3;
        int srcColor = context.getResources().getColor(R.color.delete_color_filter);
        this.mTrashPaint.setColorFilter(new PorterDuffColorFilter(srcColor, PorterDuff.Mode.SRC_ATOP));
        int snagColor = context.getResources().getColor(R.color.snag_callout_color);
        Paint estimatedPaint = new Paint();
        estimatedPaint.setColor(snagColor);
        estimatedPaint.setStrokeWidth(3.0f);
        estimatedPaint.setAntiAlias(true);
        this.mDimPaint.setColorFilter(new PorterDuffColorFilter(2130706432, PorterDuff.Mode.SRC_ATOP));
        this.mDragAnimation = new DragAnimation[3];
    }

    @Override // com.sec.android.app.twlauncher.DragController
    public void startDrag(View v, DragSource source, Object dragInfo, int dragAction) {
        if (this.mInputMethodManager == null) {
            this.mInputMethodManager = (InputMethodManager) getContext().getSystemService("input_method");
        }
        this.mInputMethodManager.hideSoftInputFromWindow(getWindowToken(), 0);
        if (this.mMenuListener != null) {
            this.mMenuListener.onDragStart(v, source, dragInfo, dragAction);
        } else if (this.mListener != null) {
            this.mListener.onDragStart(v, source, dragInfo, dragAction);
        }
        Rect r = this.mDragRect;
        r.set(v.getScrollX(), v.getScrollY(), 0, 0);
        offsetDescendantRectToMyCoords(v, r);
        this.mTouchOffsetX = this.mLastMotionX - r.left;
        this.mTouchOffsetY = this.mLastMotionY - r.top;
        if (dragAction == 2) {
            View child = v.findViewById(R.id.icon);
            if (child != null) {
                this.mTouchOffsetX = child.getWidth() / 2;
                this.mTouchOffsetY = child.getHeight() / 2;
            } else {
                this.mTouchOffsetX = 0.0f;
                this.mTouchOffsetY = v.getHeight() / 2;
            }
        }
        v.clearFocus();
        v.setPressed(false);
        boolean willNotCache = v.willNotCacheDrawing();
        v.setWillNotCacheDrawing(false);
        int color = v.getDrawingCacheBackgroundColor();
        v.setDrawingCacheBackgroundColor(0);
        if (color != 0) {
            v.destroyDrawingCache();
        }
        v.buildDrawingCache();
        Bitmap viewBitmap = v.getDrawingCache();
        if (viewBitmap == null) {
            Log.e(LOG_TAG, "startDrag().. drawing cache is a null");
            Toast.makeText(getContext(), "Failed to initialize dragging for the widget", 0).show();
            v.destroyDrawingCache();
            v.setWillNotCacheDrawing(willNotCache);
            v.setDrawingCacheBackgroundColor(color);
            if (this.mMenuListener == null && this.mListener != null) {
                this.mListener.onDragEnd();
                return;
            }
            return;
        }
        int width = viewBitmap.getWidth();
        int height = viewBitmap.getHeight();
        Object tag = v.getTag();
        if (tag != null && ((tag instanceof Widget) || (tag instanceof SamsungAppWidgetInfo))) {
            this.mAnimationTo = DRAG_SCALE_WIDGET;
        } else {
            this.mAnimationTo = DRAG_SCALE;
        }
        this.mAnimationFrom = 1.0f;
        this.mAnimationDuration = ANIMATION_SCALE_UP_DURATION;
        this.mAnimationState = 1;
        this.mAnimationType = 1;
        this.mDragBitmap = Bitmap.createBitmap(viewBitmap);
        v.destroyDrawingCache();
        v.setWillNotCacheDrawing(willNotCache);
        v.setDrawingCacheBackgroundColor(color);
        Bitmap dragBitmap = this.mDragBitmap;
        this.mBitmapOffsetX = (dragBitmap.getWidth() - width) / 2;
        this.mBitmapOffsetY = (dragBitmap.getHeight() - height) / 2;
        if (dragAction == 0) {
            v.setVisibility(4);
        }
        this.mDragPaint = this.mDimPaint;
        this.mDragging = true;
        this.mShouldDrop = true;
        this.mOriginator = v;
        this.mDragSource = source;
        this.mDragInfo = dragInfo;
        this.mVibrator.vibrate(35L);
        this.mEnteredRegion = false;
        invalidate();
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEvent(KeyEvent event) {
        return this.mDragging || super.dispatchKeyEvent(event);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        System.currentTimeMillis();
        super.dispatchDraw(canvas);
        if (this.mDragging && this.mDragBitmap != null) {
            if (this.mAnimationState == 1) {
                this.mAnimationStartTime = SystemClock.uptimeMillis();
                this.mAnimationState = 2;
            }
            if (this.mAnimationState == 2) {
                float normalized = (SystemClock.uptimeMillis() - this.mAnimationStartTime) / this.mAnimationDuration;
                if (normalized >= 1.0f) {
                    if (this.mAnimationType == 1) {
                        this.mAnimationState = 1;
                    } else {
                        this.mAnimationState = 3;
                    }
                }
                float value = this.mAnimationFrom + ((this.mAnimationTo - this.mAnimationFrom) * Math.min(normalized, 1.0f));
                switch (this.mAnimationType) {
                    case 1:
                        Bitmap dragBitmap = this.mDragBitmap;
                        canvas.save();
                        canvas.translate(((getScrollX() + this.mLastMotionX) - this.mTouchOffsetX) - this.mBitmapOffsetX, ((getScrollY() + this.mLastMotionY) - this.mTouchOffsetY) - this.mBitmapOffsetY);
                        canvas.translate((dragBitmap.getWidth() * (1.0f - value)) / 2.0f, (dragBitmap.getHeight() * (1.0f - value)) / 2.0f);
                        canvas.scale(value, value);
                        canvas.drawBitmap(dragBitmap, 0.0f, 0.0f, this.mDragPaint);
                        canvas.restore();
                        break;
                }
                if (this.mAnimationState != 3) {
                    if (this.mAnimationState == 1) {
                        float to = this.mAnimationTo;
                        this.mAnimationTo = 1.0f;
                        this.mAnimationFrom = to;
                    }
                    postInvalidate();
                }
            } else {
                canvas.drawBitmap(this.mDragBitmap, ((getScrollX() + this.mLastMotionX) - this.mTouchOffsetX) - this.mBitmapOffsetX, ((getScrollY() + this.mLastMotionY) - this.mTouchOffsetY) - this.mBitmapOffsetY, this.mDragPaint);
            }
        }
        if (this.mIsDragAnimation) {
            boolean animate = false;
            int size = this.mDragAnimation.length;
            for (int i = 0; i < size; i++) {
                DragAnimation ani = this.mDragAnimation[i];
                if (ani != null) {
                    int xOffset = 0;
                    if (this.mMenuListener != null) {
                        xOffset = this.mMenuListener.getDragAnimationXOffset(ani.mAnimationView);
                    }
                    canvas.save();
                    canvas.translate(ani.mXOffset - xOffset, 0.0f);
                    if (ani.draw(canvas)) {
                        animate = true;
                    } else {
                        this.mDragAnimation[i] = null;
                    }
                    canvas.restore();
                }
            }
            if (animate) {
                postInvalidate();
            } else {
                this.mIsDragAnimation = false;
            }
        }
    }

    private void endDrag() {
        if (this.mDragging) {
            this.mDragging = false;
            if (this.mDragBitmap != null) {
                this.mDragBitmap.recycle();
            }
            if (this.mMenuListener == null && this.mOriginator != null) {
                this.mOriginator.setVisibility(0);
            }
            if (this.mListener != null) {
                this.mListener.onDragEnd();
            }
        }
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int action = ev.getAction();
        float x = ev.getX();
        float y = ev.getY();
        switch (action) {
            case 0:
                this.mLastMotionX = x;
                this.mLastMotionY = y;
                this.mLastDropTarget = null;
                break;
            case 1:
            case 3:
                if (this.mShouldDrop && drop(x, y)) {
                    this.mShouldDrop = false;
                }
                endDrag();
                break;
        }
        return this.mDragging;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        if (!this.mDragging) {
            return false;
        }
        int action = ev.getAction();
        float x = ev.getX();
        float y = ev.getY();
        switch (action) {
            case 0:
                this.mLastMotionX = x;
                this.mLastMotionY = y;
                if (x < 50.0f || x > getWidth() - SCROLL_ZONE) {
                    this.mScrollState = 1;
                    postDelayed(this.mScrollRunnable, 600L);
                } else {
                    this.mScrollState = 0;
                }
                return true;
            case 1:
                removeCallbacks(this.mScrollRunnable);
                if (this.mShouldDrop) {
                    drop(x, y);
                    this.mShouldDrop = false;
                }
                endDrag();
                return true;
            case 2:
                int scrollX = getScrollX();
                int scrollY = getScrollY();
                float touchX = this.mTouchOffsetX;
                float touchY = this.mTouchOffsetY;
                int offsetX = this.mBitmapOffsetX;
                int offsetY = this.mBitmapOffsetY;
                int left = (int) (((scrollX + this.mLastMotionX) - touchX) - offsetX);
                int top = (int) (((scrollY + this.mLastMotionY) - touchY) - offsetY);
                Bitmap dragBitmap = this.mDragBitmap;
                int width = dragBitmap.getWidth();
                int height = dragBitmap.getHeight();
                Rect rect = this.mRect;
                rect.set(left - 1, top - 1, left + width + 1, top + height + 1);
                this.mLastMotionX = x;
                this.mLastMotionY = y;
                int left2 = (int) (((scrollX + x) - touchX) - offsetX);
                int top2 = (int) (((scrollY + y) - touchY) - offsetY);
                rect.union(left2 - 1, top2 - 1, left2 + width + 1, top2 + height + 1);
                int[] coordinates = this.mDropCoordinates;
                DropTarget dropTarget = findDropTarget((int) x, (int) y, coordinates);
                if (dropTarget != null) {
                    if (this.mLastDropTarget == dropTarget) {
                        dropTarget.onDragOver(this.mDragSource, coordinates[0], coordinates[1], (int) this.mTouchOffsetX, (int) this.mTouchOffsetY, this.mDragInfo);
                    } else {
                        if (this.mLastDropTarget != null) {
                            this.mLastDropTarget.onDragExit(this.mDragSource, coordinates[0], coordinates[1], (int) this.mTouchOffsetX, (int) this.mTouchOffsetY, this.mDragInfo);
                        }
                        dropTarget.onDragEnter(this.mDragSource, coordinates[0], coordinates[1], (int) this.mTouchOffsetX, (int) this.mTouchOffsetY, this.mDragInfo);
                    }
                } else if (this.mLastDropTarget != null) {
                    this.mLastDropTarget.onDragExit(this.mDragSource, coordinates[0], coordinates[1], (int) this.mTouchOffsetX, (int) this.mTouchOffsetY, this.mDragInfo);
                }
                invalidate(rect);
                this.mLastDropTarget = dropTarget;
                boolean inDragRegion = false;
                if (this.mDragRegion != null) {
                    RectF region = this.mDragRegion;
                    boolean inRegion = region.contains(ev.getRawX(), ev.getRawY());
                    if (!this.mEnteredRegion && inRegion) {
                        this.mDragPaint = this.mTrashPaint;
                        this.mEnteredRegion = true;
                        inDragRegion = true;
                    } else if (this.mEnteredRegion && !inRegion) {
                        this.mDragPaint = this.mDimPaint;
                        this.mEnteredRegion = false;
                    }
                }
                if (!inDragRegion && x < 50.0f) {
                    if (this.mScrollState == 0) {
                        this.mScrollState = 1;
                        this.mScrollRunnable.setDirection(0);
                        postDelayed(this.mScrollRunnable, 600L);
                    }
                } else if (!inDragRegion && x > getWidth() - SCROLL_ZONE) {
                    if (this.mScrollState == 0) {
                        this.mScrollState = 1;
                        this.mScrollRunnable.setDirection(1);
                        postDelayed(this.mScrollRunnable, 600L);
                    }
                } else if (this.mScrollState == 1) {
                    this.mScrollState = 0;
                    this.mScrollRunnable.setDirection(1);
                    removeCallbacks(this.mScrollRunnable);
                }
                return true;
            case 3:
                endDrag();
                return true;
            default:
                return true;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private boolean drop(float x, float y) {
        invalidate();
        int[] coordinates = this.mDropCoordinates;
        DropTarget dropTargetFindDropTarget = findDropTarget((int) x, (int) y, coordinates);
        if (dropTargetFindDropTarget != null) {
            dropTargetFindDropTarget.onDragExit(this.mDragSource, coordinates[0], coordinates[1], (int) this.mTouchOffsetX, (int) this.mTouchOffsetY, this.mDragInfo);
            if (dropTargetFindDropTarget.acceptDrop(this.mDragSource, coordinates[0], coordinates[1], (int) this.mTouchOffsetX, (int) this.mTouchOffsetY, this.mDragInfo)) {
                dropTargetFindDropTarget.onDrop(this.mDragSource, coordinates[0], coordinates[1], (int) this.mTouchOffsetX, (int) this.mTouchOffsetY, this.mDragInfo);
                this.mDragSource.onDropCompleted((View) dropTargetFindDropTarget, true);
                return true;
            }
            this.mDragSource.onDropCompleted((View) dropTargetFindDropTarget, false);
            return true;
        }
        this.mDragSource.onDropCompleted((View) dropTargetFindDropTarget, false);
        return false;
    }

    DropTarget findDropTarget(int x, int y, int[] dropCoordinates) {
        return findDropTarget(this, x, y, dropCoordinates);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private DropTarget findDropTarget(ViewGroup container, int x, int y, int[] dropCoordinates) {
        Rect r = this.mDragRect;
        int count = container.getChildCount();
        int scrolledX = x + container.getScrollX();
        int scrolledY = y + container.getScrollY();
        View ignoredDropTarget = this.mIgnoredDropTarget;
        if (this.mMenuListener != null) {
            ignoredDropTarget = null;
        }
        for (int i = count - 1; i >= 0; i--) {
            View childAt = container.getChildAt(i);
            if (childAt.getVisibility() == 0 && childAt != ignoredDropTarget) {
                childAt.getHitRect(r);
                if (r.contains(scrolledX, scrolledY)) {
                    DropTarget target = null;
                    if (childAt instanceof ViewGroup) {
                        x = scrolledX - childAt.getLeft();
                        y = scrolledY - childAt.getTop();
                        target = findDropTarget((ViewGroup) childAt, x, y, dropCoordinates);
                    }
                    if (target != null) {
                        return target;
                    }
                    if (childAt instanceof DropTarget) {
                        DropTarget childTarget = (DropTarget) childAt;
                        if (childTarget.acceptDrop(this.mDragSource, x, y, 0, 0, this.mDragInfo)) {
                            dropCoordinates[0] = x;
                            dropCoordinates[1] = y;
                            return (DropTarget) childAt;
                        }
                        return null;
                    }
                } else {
                    continue;
                }
            }
        }
        return null;
    }

    public void setDragScoller(DragScroller scroller) {
        this.mDragScroller = scroller;
    }

    public void setDragMenuScoller(DragScroller scroller) {
        this.mDragMenuScroller = scroller;
    }

    public void setDragListener(DragController.DragListener l) {
        this.mListener = l;
    }

    public void setDragMenuListener(DragController.DragListener l) {
        this.mMenuListener = l;
    }

    public void removeDragListener(DragController.DragListener l) {
        this.mListener = null;
    }

    void setIgnoredDropTarget(View view) {
        this.mIgnoredDropTarget = view;
    }

    void setDeleteRegion(RectF region) {
        this.mDragRegion = region;
    }

    private class ScrollRunnable implements Runnable {
        private int mDirection;

        ScrollRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (DragLayer.this.mDragScroller != null) {
                if (DragLayer.this.mMenuListener != null) {
                    if (this.mDirection == 0) {
                        DragLayer.this.mDragMenuScroller.scrollLeft();
                    } else {
                        DragLayer.this.mDragMenuScroller.scrollRight();
                    }
                } else if (this.mDirection == 0) {
                    DragLayer.this.mDragScroller.scrollLeft();
                } else {
                    DragLayer.this.mDragScroller.scrollRight();
                }
                DragLayer.this.mScrollState = 0;
            }
        }

        void setDirection(int direction) {
            this.mDirection = direction;
        }
    }

    View getOriginator() {
        return this.mOriginator;
    }

    @Override // com.sec.android.app.twlauncher.DragController
    public void startAnimation(View v, float fromX, float toX, float fromY, float toY, float xOffset, float yOffset, int duration) {
        int size = this.mDragAnimation.length;
        for (int i = 0; i < size; i++) {
            if (this.mDragAnimation[i] == null) {
                DragAnimation[] dragAnimationArr = this.mDragAnimation;
                DragAnimation ani = new DragAnimation(new DecelerateInterpolator());
                dragAnimationArr[i] = ani;
                ani.setAnimation(v, fromX, toX, fromY, toY, xOffset, yOffset, duration);
                this.mIsDragAnimation = true;
                invalidate();
                return;
            }
        }
    }
}
