package com.sec.android.app.twlauncher;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/* JADX INFO: loaded from: classes.dex */
public class PageIndicator {
    private static final int ANIMATION_DURATION = 200;
    private static final int ANIMATION_STATE_DONE = 3;
    private static final int ANIMATION_STATE_RUNNING = 2;
    private static final int ANIMATION_STATE_STARTING = 1;
    private static final int DRAW_STATE_LARGE = 3;
    private static final int DRAW_STATE_MIDDLE = 2;
    private static final int DRAW_STATE_NONE = 0;
    private static final int DRAW_STATE_SMALL = 1;
    public static final int INVALID_AREA = -1;
    public static final int LEFT_MORE_AREA = -2;
    public static final int RIGHT_MORE_AREA = -3;
    public static final int VISIBLE_PAGEINDICATOR_COUNT_MAX = 9;
    private static final float[] rate = {0.0f, 0.38f, 0.82f, 1.0f};
    boolean mEnableShowHide;
    boolean mEnableTouch;
    int mFirstTextIndex;
    int mGap;
    boolean mIsDraw;
    boolean mIsHiding;
    boolean mIsVisibleLeftMore;
    boolean mIsVisibleRightMore;
    int mLeft;
    Drawable mMoreDrawable;
    int mMoreGap;
    Page[] mPage;
    Drawable mPageDrawable;
    int mTextSize;
    int mTop;
    int mTotalPageCount;
    int mTwoNumTextSize;
    int mCurrentPage = -1;
    Paint mTextPaint = new Paint();

    public PageIndicator() {
        this.mTextPaint.setAntiAlias(true);
        this.mTextPaint.setTextAlign(Paint.Align.CENTER);
        this.mTextPaint.setColor(-16777216);
        this.mIsDraw = true;
        this.mEnableTouch = true;
    }

    public void setPageDrawable(Drawable d) {
        this.mPageDrawable = d;
    }

    public void setMoreDrawable(Drawable d) {
        this.mMoreDrawable = d;
    }

    public void enableShowHide(boolean enable) {
        this.mEnableShowHide = enable;
        this.mIsDraw = !enable;
        this.mEnableTouch = !enable;
    }

    public void show() {
        if (this.mEnableShowHide && !this.mIsDraw) {
            boolean draw = this.mIsDraw;
            this.mIsDraw = true;
            this.mIsHiding = false;
            int pageCount = this.mTotalPageCount;
            for (int i = 0; i < pageCount && !draw; i++) {
                this.mPage[i].initDrawState();
            }
        }
    }

    public void hide() {
        if (this.mEnableShowHide) {
            int pageCount = this.mTotalPageCount;
            for (int i = 0; i < pageCount; i++) {
                this.mPage[i].setDrawState(0);
            }
            this.mIsHiding = true;
        }
    }

    boolean draw(Canvas canvas) {
        if (this.mPageDrawable == null || !this.mIsDraw) {
            return false;
        }
        boolean redraw = false;
        int pageCount = this.mTotalPageCount;
        int gap = this.mGap;
        int moreGap = this.mMoreGap;
        canvas.save();
        canvas.translate(this.mLeft, this.mTop);
        if (this.mIsVisibleLeftMore && this.mMoreDrawable != null) {
            int move = this.mMoreDrawable.getIntrinsicWidth() + moreGap;
            canvas.translate(-move, 0.0f);
            this.mMoreDrawable.draw(canvas);
            canvas.translate(move, 0.0f);
        }
        for (int i = 0; i < pageCount; i++) {
            boolean animating = this.mPage[i].draw(canvas, this.mFirstTextIndex + i);
            if (animating) {
                redraw = true;
            }
            canvas.translate(this.mPageDrawable.getIntrinsicWidth() + gap, 0.0f);
        }
        if (this.mIsVisibleRightMore && this.mMoreDrawable != null) {
            canvas.translate(moreGap - gap, 0.0f);
            this.mMoreDrawable.draw(canvas);
        }
        canvas.restore();
        if (!redraw && this.mIsHiding) {
            this.mIsHiding = false;
            this.mIsDraw = false;
        }
        return redraw;
    }

    void enableLeftMore(boolean enable) {
        this.mIsVisibleLeftMore = enable;
    }

    void enableRightMore(boolean enable) {
        this.mIsVisibleRightMore = enable;
    }

    void setGap(int gap) {
        setGap(gap, gap);
    }

    void setGap(int gap, int moregap) {
        this.mGap = gap;
        this.mMoreGap = moregap;
    }

    void setOffset(int left, int top) {
        this.mTop = top;
        this.mLeft = left;
    }

    void setPageCount(int count) {
        if (count > 9) {
            count = 9;
        }
        if (this.mTotalPageCount != count) {
            this.mPage = new Page[count];
            for (int i = 0; i < count; i++) {
                this.mPage[i] = new Page();
            }
        }
        this.mTotalPageCount = count;
    }

    void setCurrentPage(int current) {
        this.mCurrentPage = current;
        if (!this.mIsHiding) {
            int pageCount = this.mTotalPageCount;
            for (int i = 0; i < pageCount; i++) {
                if (i == current) {
                    if (this.mFirstTextIndex + i < 9) {
                        this.mPage[i].setDrawState(2);
                    } else {
                        this.mPage[i].setDrawState(3);
                    }
                } else if (i == current - 1 || i == current + 1) {
                    this.mPage[i].setDrawState(1);
                } else {
                    this.mPage[i].setDrawState(1);
                }
            }
        }
    }

    void setTextSize(int size) {
        this.mTextSize = size;
        this.mTextPaint.setTextSize(this.mTextSize);
    }

    void setTwoNumTextSize(int size) {
        this.mTwoNumTextSize = size;
    }

    void setFirstTextNum(int index) {
        this.mFirstTextIndex = index;
    }

    int getPageTouchArea(int x, int y) {
        if (this.mPageDrawable == null || !this.mEnableTouch) {
            return -1;
        }
        int pageCount = this.mTotalPageCount;
        int gap = this.mGap;
        int moreGap = this.mMoreGap;
        int left = this.mLeft;
        int touchArea = gap / 2;
        int width = this.mPageDrawable.getIntrinsicWidth();
        int height = this.mPageDrawable.getIntrinsicHeight();
        Rect rect = new Rect();
        rect.top = 0;
        rect.bottom = this.mTop + height + 8;
        if (this.mIsVisibleLeftMore) {
            rect.left = ((left - this.mMoreDrawable.getIntrinsicWidth()) - moreGap) - touchArea;
            rect.right = left;
            if (rect.contains(x, y)) {
                return -2;
            }
        }
        if (this.mIsVisibleRightMore) {
            rect.left = (width * 9) + left + (gap * 7);
            rect.right = rect.left + this.mMoreDrawable.getIntrinsicWidth() + touchArea;
            if (rect.contains(x, y)) {
                return -3;
            }
        }
        int i = 0;
        while (i < pageCount) {
            rect.left = (((width * i) + left) + ((i > 0 ? i - 1 : 0) * gap)) - touchArea;
            rect.right = rect.left + width + (touchArea * 2);
            if (!rect.contains(x, y)) {
                i++;
            } else {
                return this.mFirstTextIndex + i;
            }
        }
        return -1;
    }

    public class Page {
        float mAnimationFrom;
        long mAnimationStartTime;
        float mAnimationTo;
        int mPrevDrawState = 1;
        int mDrawState = 1;
        int mAnimationState = 3;
        int mAnimationDuration = PageIndicator.ANIMATION_DURATION;

        public Page() {
        }

        void initDrawState() {
            this.mPrevDrawState = 0;
            this.mDrawState = 0;
        }

        void setDrawState(int drawState) {
            this.mPrevDrawState = this.mDrawState;
            this.mDrawState = drawState;
            if (this.mDrawState != this.mPrevDrawState) {
                this.mAnimationState = 1;
                this.mAnimationTo = PageIndicator.rate[this.mDrawState];
                this.mAnimationFrom = PageIndicator.rate[this.mPrevDrawState];
            }
        }

        boolean draw(Canvas canvas) {
            return draw(canvas, -1);
        }

        boolean draw(Canvas canvas, int index) {
            if (this.mAnimationState == 1) {
                this.mAnimationStartTime = SystemClock.uptimeMillis();
                this.mAnimationState = 2;
            }
            Paint p = PageIndicator.this.mTextPaint;
            if (this.mAnimationState == 2) {
                float normalized = (SystemClock.uptimeMillis() - this.mAnimationStartTime) / this.mAnimationDuration;
                if (normalized >= 1.0f) {
                    this.mAnimationState = 3;
                }
                float value = this.mAnimationFrom + ((this.mAnimationTo - this.mAnimationFrom) * Math.min(normalized, 1.0f));
                canvas.save();
                canvas.translate((PageIndicator.this.mPageDrawable.getIntrinsicWidth() * (1.0f - value)) / 2.0f, (PageIndicator.this.mPageDrawable.getIntrinsicWidth() * (1.0f - value)) / 2.0f);
                canvas.scale(value, value);
                PageIndicator.this.mPageDrawable.draw(canvas);
                if (index != -1 && value > PageIndicator.rate[1] && value < PageIndicator.rate[2]) {
                    p.setTextSize(PageIndicator.this.mTextSize);
                    canvas.drawText("" + (index + 1), PageIndicator.this.mPageDrawable.getIntrinsicWidth() / 2, (PageIndicator.this.mPageDrawable.getIntrinsicWidth() / 2) - ((p.ascent() + p.descent()) / 2.0f), p);
                }
                canvas.restore();
                if (index != -1 && value >= PageIndicator.rate[2]) {
                    p.setTextSize(PageIndicator.this.mTextSize * PageIndicator.rate[2]);
                    canvas.drawText("" + (index + 1), PageIndicator.this.mPageDrawable.getIntrinsicWidth() / 2, (PageIndicator.this.mPageDrawable.getIntrinsicWidth() / 2) - ((p.ascent() + p.descent()) / 2.0f), p);
                }
            } else if (this.mAnimationState == 3) {
                float value2 = PageIndicator.rate[this.mDrawState];
                canvas.save();
                canvas.translate((PageIndicator.this.mPageDrawable.getIntrinsicWidth() * (1.0f - value2)) / 2.0f, (PageIndicator.this.mPageDrawable.getIntrinsicWidth() * (1.0f - value2)) / 2.0f);
                canvas.scale(value2, value2);
                PageIndicator.this.mPageDrawable.draw(canvas);
                canvas.restore();
                if (index != -1 && value2 >= PageIndicator.rate[2]) {
                    p.setTextSize(PageIndicator.this.mTextSize * PageIndicator.rate[2]);
                    canvas.drawText("" + (index + 1), PageIndicator.this.mPageDrawable.getIntrinsicWidth() / 2, (PageIndicator.this.mPageDrawable.getIntrinsicWidth() / 2) - ((p.ascent() + p.descent()) / 2.0f), p);
                }
            }
            return this.mAnimationState != 3;
        }
    }
}
