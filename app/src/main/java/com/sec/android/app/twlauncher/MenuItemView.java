package com.sec.android.app.twlauncher;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class MenuItemView extends LinearLayout {
    private Drawable mBadgeDrawable;
    private int mBadgeRightOffset;
    private int mBadgeTopOffset;
    private ColorFilter mColorFilter;
    private int mFocusMargin;
    private Drawable mFocusedDrawable;
    private int mFontSizeDefault;
    private int mFontSizeSmall;
    private boolean mIsFocused;
    private boolean mIsPressed;
    private Paint mPaint;
    private Rect mTmpRect;
    private int mTopOffset;

    public MenuItemView(Context context) {
        this(context, null);
    }

    public MenuItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mTmpRect = new Rect();
        this.mPaint = new Paint();
        init();
    }

    private void init() {
        Resources res = getResources();
        this.mTopOffset = res.getDimensionPixelSize(R.dimen.menu_item_top_space);
        this.mFocusMargin = res.getDimensionPixelSize(R.dimen.menu_item_focus_margin);
        this.mFocusedDrawable = res.getDrawable(R.drawable.focused_application_background);
        this.mBadgeDrawable = res.getDrawable(R.drawable.homescreen_menu_noti_bg);
        this.mColorFilter = new PorterDuffColorFilter(2130706432, PorterDuff.Mode.SRC_ATOP);
        this.mBadgeTopOffset = res.getDimensionPixelSize(R.dimen.badge_top_offset);
        this.mBadgeRightOffset = res.getDimensionPixelSize(R.dimen.badge_right_offset);
        this.mFontSizeDefault = res.getDimensionPixelSize(R.dimen.badge_fontsize_default);
        this.mFontSizeSmall = res.getDimensionPixelSize(R.dimen.badge_fontsize_small);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setTextSize(this.mFontSizeDefault);
        this.mPaint.setColor(-1);
        this.mPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setImageDrawable(Drawable d) {
        ImageView imageView = (ImageView) findViewById(R.id.icon);
        imageView.setImageDrawable(d);
    }

    public void setText(CharSequence text) {
        TextView textView = (TextView) findViewById(R.id.name);
        textView.setText(text);
    }

    @Override // android.view.View
    public void setBackgroundResource(int resid) {
        ImageView imageView = (ImageView) findViewById(R.id.icon);
        imageView.setBackgroundResource(resid);
    }

    @Override // android.view.View
    public void setBackgroundDrawable(Drawable d) {
        ImageView imageView = (ImageView) findViewById(R.id.icon);
        imageView.setBackgroundDrawable(d);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        int[] state = getDrawableState();
        ImageView imageView = (ImageView) findViewById(R.id.icon);
        Drawable d = imageView.getBackground();
        if (d != null) {
            d.setState(state);
        }
        int count = state.length;
        for (int i = 0; i < count; i++) {
            if (state[i] == 16842919) {
                this.mIsPressed = true;
                invalidate();
                return;
            } else {
                if (state[i] == 16842908) {
                    this.mIsFocused = true;
                    this.mIsPressed = false;
                    invalidate();
                    return;
                }
            }
        }
        if (this.mIsPressed || this.mIsFocused) {
            this.mIsPressed = false;
            this.mIsFocused = false;
            invalidate();
        }
    }

    private void drawBadge(Canvas canvas, View view) {
        Object tag = getTag();
        if (tag != null && (tag instanceof ApplicationInfo)) {
            ApplicationInfo info = (ApplicationInfo) tag;
            if (info.badgeCount > 0) {
                int width = this.mBadgeDrawable.getIntrinsicWidth();
                int height = this.mBadgeDrawable.getIntrinsicHeight();
                int left = (view.getRight() + this.mBadgeRightOffset) - width;
                int top = view.getTop() + this.mBadgeTopOffset;
                if (this.mIsPressed) {
                    this.mBadgeDrawable.setColorFilter(this.mColorFilter);
                    this.mPaint.setColorFilter(this.mColorFilter);
                } else {
                    this.mBadgeDrawable.setColorFilter(null);
                    this.mPaint.setColorFilter(null);
                }
                this.mBadgeDrawable.setBounds(left, top, left + width, top + height);
                this.mBadgeDrawable.draw(canvas);
                if (info.badgeCount >= 100) {
                    this.mPaint.setTextSize(this.mFontSizeSmall);
                } else {
                    this.mPaint.setTextSize(this.mFontSizeDefault);
                }
                canvas.drawText("" + info.badgeCount, ((width / 2) + left) - 1, (((height / 2) + top) - ((this.mPaint.ascent() + this.mPaint.descent()) / 2.0f)) - 1.0f, this.mPaint);
            }
        }
    }

    @Override // android.view.ViewGroup
    protected boolean drawChild(Canvas canvas, View view, long drawingTime) {
        if (view instanceof ImageView) {
            if (this.mIsPressed) {
                ImageView iv = (ImageView) view;
                Drawable d = iv.getDrawable();
                if (d != null) {
                    d.setColorFilter(this.mColorFilter);
                }
                Drawable bg = iv.getBackground();
                if (bg != null) {
                    bg.setColorFilter(this.mColorFilter);
                }
                boolean ret = super.drawChild(canvas, view, drawingTime);
                if (d != null) {
                    d.clearColorFilter();
                }
                if (bg != null) {
                    bg.clearColorFilter();
                }
                drawBadge(canvas, view);
                return ret;
            }
            if (this.mIsFocused) {
                int offset = this.mFocusMargin;
                Rect r = this.mTmpRect;
                r.left = view.getLeft() - offset;
                r.right = view.getLeft() + view.getWidth() + offset;
                r.top = view.getTop() - offset;
                r.bottom = view.getTop() + view.getHeight() + offset;
                this.mFocusedDrawable.setBounds(r);
                this.mFocusedDrawable.draw(canvas);
                boolean ret2 = super.drawChild(canvas, view, drawingTime);
                drawBadge(canvas, view);
                return ret2;
            }
            boolean ret3 = super.drawChild(canvas, view, drawingTime);
            drawBadge(canvas, view);
            return ret3;
        }
        return super.drawChild(canvas, view, drawingTime);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        int count = getChildCount();
        int offset = this.mTopOffset;
        if (offset > 0) {
            for (int i = 0; i < count; i++) {
                View v = getChildAt(i);
                v.layout(v.getLeft(), v.getTop() + offset, v.getRight(), v.getBottom() + offset);
            }
        }
    }
}
